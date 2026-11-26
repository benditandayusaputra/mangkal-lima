package id.mangkal.plan;

import id.mangkal.common.Jakarta;
import id.mangkal.jobs.MessageTemplate;
import id.mangkal.jobs.NewOutboxJob;
import id.mangkal.jobs.OutboxJob;
import id.mangkal.jobs.OutboxKeys;
import id.mangkal.jobs.OutboxKind;
import java.time.Clock;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

@Component
class PlanNotifications {

    private static final LocalTime MORNING = LocalTime.of(5, 0);
    private static final long REMINDER_LEAD_MINUTES = 15;
    private static final long DAY_OUTCOME_DELAY_MINUTES = 30;

    private final JdbcClient jdbc;
    private final Clock clock;

    PlanNotifications(JdbcClient jdbc, Clock clock) {
        this.jdbc = jdbc;
        this.clock = clock;
    }

    List<NewOutboxJob> jobsFor(PlanRow plan, PlanningVendor vendor, List<StopRow> mainStops, PlanChange change) {
        OffsetDateTime now = Jakarta.now(clock);
        List<NewOutboxJob> jobs = new ArrayList<>();
        Map<String, String> base = Map.of(
                OutboxKeys.VENDOR,
                vendor.id().toString(),
                OutboxKeys.PLAN,
                plan.id().toString());
        jobs.add(job(OutboxKind.GENERATE_AUDIO, base, now, "audio:" + plan.id()));
        if (change == PlanChange.INITIAL) {
            OffsetDateTime morning = later(Jakarta.at(plan.date(), MORNING), now);
            jobs.add(template(
                    base, MessageTemplate.MORNING_PLAN, morning, "morning:" + vendor.id() + ":" + plan.date()));
        } else if (!mainStops.isEmpty()) {
            jobs.add(template(base, MessageTemplate.PLAN_CHANGED, now, "changed:" + plan.id()));
        }
        for (StopRow stop : mainStops) {
            jobs.addAll(stopJobs(base, vendor, stop, now));
        }
        lastEnd(mainStops)
                .map(end -> end.plusMinutes(DAY_OUTCOME_DELAY_MINUTES))
                .filter(now::isBefore)
                .ifPresent(at -> jobs.add(job(
                        OutboxKind.ASK_DAY_OUTCOME,
                        with(base, OutboxKeys.DATE, plan.date().toString()),
                        at,
                        "day:" + vendor.id() + ":" + plan.date())));
        return withSimulation(vendor.id(), jobs);
    }

    private List<NewOutboxJob> stopJobs(
            Map<String, String> base, PlanningVendor vendor, StopRow stop, OffsetDateTime now) {
        Map<String, String> payload = with(base, OutboxKeys.STOP, stop.id().toString());
        List<NewOutboxJob> jobs = new ArrayList<>();
        OffsetDateTime reminderAt = stop.startsAt().minusMinutes(REMINDER_LEAD_MINUTES);
        if (stop.seq() > 1 && vendor.isReminderEnabled() && reminderAt.isAfter(now)) {
            jobs.add(template(payload, MessageTemplate.MOVE_REMINDER, reminderAt, "remind:" + stop.id()));
        }
        if (stop.endsAt().isAfter(now)) {
            jobs.add(job(OutboxKind.ASK_REPORT, payload, stop.endsAt(), "ask:" + stop.id()));
        }
        return jobs;
    }

    private List<NewOutboxJob> withSimulation(UUID vendorId, List<NewOutboxJob> jobs) {
        Optional<String> session = jdbc.sql("select id::text from sim_sessions where vendor_id = :vendor")
                .param("vendor", vendorId)
                .query(String.class)
                .optional();
        return session.map(id -> jobs.stream()
                        .map(job -> job.withPayload(OutboxJob.SIM_SESSION, id))
                        .toList())
                .orElse(jobs);
    }

    private static Optional<OffsetDateTime> lastEnd(List<StopRow> stops) {
        return stops.stream().map(StopRow::endsAt).max(OffsetDateTime::compareTo);
    }

    private static NewOutboxJob template(
            Map<String, String> payload, MessageTemplate template, OffsetDateTime at, String dedupeKey) {
        return job(OutboxKind.SEND_TEMPLATE, with(payload, OutboxKeys.TEMPLATE, template.name()), at, dedupeKey);
    }

    private static NewOutboxJob job(OutboxKind kind, Map<String, String> payload, OffsetDateTime at, String dedupeKey) {
        return new NewOutboxJob(kind, payload, at, dedupeKey);
    }

    private static Map<String, String> with(Map<String, String> payload, String key, String value) {
        Map<String, String> extended = new HashMap<>(payload);
        extended.put(key, value);
        return Map.copyOf(extended);
    }

    private static OffsetDateTime later(OffsetDateTime first, OffsetDateTime second) {
        return first.isAfter(second) ? first : second;
    }
}
