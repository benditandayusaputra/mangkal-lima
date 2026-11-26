package id.mangkal.channel.simulator;

import id.mangkal.channel.simulator.SimRepository.StoredEntry;
import id.mangkal.common.ApiException;
import id.mangkal.common.Ids;
import id.mangkal.common.Jakarta;
import id.mangkal.common.SecureTokens;
import id.mangkal.common.SwitchableClock;
import id.mangkal.conversation.ChannelKind;
import id.mangkal.conversation.ChatMessage;
import id.mangkal.conversation.ConversationRef;
import id.mangkal.conversation.ConversationService;
import id.mangkal.conversation.InboundMessage;
import id.mangkal.conversation.InboundType;
import id.mangkal.conversation.MessageDirection;
import id.mangkal.jobs.OutboxDispatcher;
import id.mangkal.jobs.OutboxQueue;
import id.mangkal.plan.PlanQueryService;
import id.mangkal.plan.PlanService;
import id.mangkal.plan.PlannedStopTime;
import id.mangkal.vendor.VendorDetail;
import id.mangkal.vendor.VendorService;
import java.time.Clock;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
class SimulatorService {

    private static final Duration SESSION_LIFETIME = Duration.ofHours(2);
    private static final LocalTime DAY_START = LocalTime.of(4, 30);

    private final SimRepository sessions;
    private final VendorService vendors;
    private final PlanService plans;
    private final PlanQueryService planQueries;
    private final ConversationService conversations;
    private final OutboxQueue outbox;
    private final OutboxDispatcher dispatcher;
    private final Clock clock;

    SimulatorService(
            SimRepository sessions,
            VendorService vendors,
            PlanService plans,
            PlanQueryService planQueries,
            ConversationService conversations,
            OutboxQueue outbox,
            OutboxDispatcher dispatcher,
            Clock clock) {
        this.sessions = sessions;
        this.vendors = vendors;
        this.plans = plans;
        this.planQueries = planQueries;
        this.conversations = conversations;
        this.outbox = outbox;
        this.dispatcher = dispatcher;
        this.clock = clock;
    }

    SimSessionView create(SimPersona persona) {
        VendorDetail vendor = vendors.register(null, Personas.of(persona), true);
        String token = SecureTokens.newToken();
        LocalDate date = Jakarta.today(clock).plusDays(1);
        OffsetDateTime simClock = Jakarta.at(date, DAY_START);
        OffsetDateTime expiresAt = Jakarta.now(clock).plus(SESSION_LIFETIME);
        SimSession session =
                new SimSession(Ids.newId(), SimSession.hashOf(token), vendor.id(), simClock, expiresAt, persona);
        sessions.insert(session);
        ConversationRef conversation =
                conversations.openFor(ChannelKind.SIMULATOR, session.id().toString(), vendor.id());
        conversations.touch(conversation.id(), simClock);
        SwitchableClock.at(simClock.toInstant(), () -> plans.generateIfMissing(vendor.id(), date));
        return new SimSessionView(session.id(), token, persona, simClock, expiresAt, List.of());
    }

    SimTurn input(UUID id, String token, SimInputRequest request) {
        SimSession session = open(id, token);
        UUID lastSeen = lastEntryId(session);
        InboundMessage inbound = new InboundMessage(
                ChannelKind.SIMULATOR,
                session.id().toString(),
                null,
                typeOf(request.type()),
                request.payload(),
                request.location(),
                session.simClock());
        SwitchableClock.at(session.simClock().toInstant(), () -> {
            conversations.handle(inbound);
            return true;
        });
        return turn(session, session.simClock(), lastSeen);
    }

    SimTurn advance(UUID id, String token, SimClockTarget target) {
        SimSession session = open(id, token);
        UUID lastSeen = lastEntryId(session);
        LocalDate date = session.simClock().toLocalDate();
        OffsetDateTime next = Jakarta.local(SimClockPlanner.next(target, session.simClock(), date, timeline(session)));
        sessions.moveClock(session.id(), next);
        SwitchableClock.at(next.toInstant(), () -> {
            outbox.claimSimulated(session.id().toString(), next).forEach(dispatcher::dispatch);
            return true;
        });
        return turn(session, next, lastSeen);
    }

    SimTranscript transcript(UUID id, String token) {
        SimSession session = open(id, token);
        List<TranscriptEntry> entries = sessions.transcript(session.id().toString()).stream()
                .map(entry -> new TranscriptEntry(entry.direction(), entry.at(), entry.message()))
                .toList();
        boolean isFinished = SimClockPlanner.isDayFinished(session.simClock(), timeline(session));
        return new SimTranscript(session.id(), session.persona(), session.simClock(), isFinished, entries);
    }

    UUID vendorOf(UUID id, String token) {
        return open(id, token).vendorId();
    }

    private SimTurn turn(SimSession session, OffsetDateTime simClock, UUID lastSeen) {
        List<ChatMessage> messages = sessions.transcript(session.id().toString()).stream()
                .filter(entry ->
                        entry.direction() == MessageDirection.OUT && entry.id().compareTo(lastSeen) > 0)
                .map(StoredEntry::message)
                .toList();
        return new SimTurn(simClock, messages, SimClockPlanner.isDayFinished(simClock, timeline(session)));
    }

    private List<PlannedStopTime> timeline(SimSession session) {
        return planQueries
                .activePlanId(session.vendorId(), session.simClock().toLocalDate())
                .map(planQueries::timeline)
                .orElse(List.of());
    }

    private UUID lastEntryId(SimSession session) {
        List<StoredEntry> entries = sessions.transcript(session.id().toString());
        return entries.isEmpty()
                ? new UUID(0, 0)
                : entries.get(entries.size() - 1).id();
    }

    private SimSession open(UUID id, String token) {
        return sessions.find(id)
                .filter(session -> session.isOpenedBy(token, Jakarta.now(clock)))
                .orElseThrow(ApiException::notFound);
    }

    private static InboundType typeOf(SimInputType type) {
        return switch (type) {
            case BUTTON -> InboundType.BUTTON;
            case TEXT -> InboundType.TEXT;
            case LOCATION -> InboundType.LOCATION;
            case VOICE_SAMPLE -> InboundType.VOICE;
        };
    }
}
