package id.mangkal.scoring;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class ReasonBuilder {

    private static final int MAX_REASONS = 2;
    private static final int FEW_COMPETITORS = 2;
    private static final int OFFICE_BREAK_FROM = 11;
    private static final int OFFICE_BREAK_TO = 13;
    private static final int SCHOOL_ARRIVAL_FROM = 6;
    private static final int SCHOOL_ARRIVAL_TO = 7;
    private static final int SCHOOL_DISMISSAL_FROM = 12;
    private static final int SCHOOL_DISMISSAL_TO = 14;
    private static final int EVENING_FROM = 18;

    public List<Reason> build(ReasonContext context) {
        List<Reason> reasons = new ArrayList<>();
        if (context.isShelteredFromRain()) {
            reasons.add(Reason.of(ReasonKind.SHELTERED_RAIN));
        }
        if (context.isBackedByPositiveReports()) {
            reasons.add(Reason.of(ReasonKind.VENDOR_REPORTS));
        }
        context.components().stream()
                .findFirst()
                .ifPresent(component -> reasons.add(fromComponent(component, context)));
        if (!context.components().isEmpty() && context.competitorCount() <= FEW_COMPETITORS) {
            reasons.add(new Reason(ReasonKind.FEW_COMPETITORS, context.competitorCount(), null));
        }
        return List.copyOf(reasons.subList(0, Math.min(MAX_REASONS, reasons.size())));
    }

    private static Reason fromComponent(CategoryContribution component, ReasonContext context) {
        return timedReason(component.category(), context)
                .map(kind -> new Reason(kind, component.count(), component.category()))
                .orElseGet(() -> new Reason(ReasonKind.NEAR_CATEGORY, component.count(), component.category()));
    }

    private static Optional<ReasonKind> timedReason(PoiCategory category, ReasonContext context) {
        int hour = context.hour();
        return switch (category) {
            case KANTOR -> within(hour, OFFICE_BREAK_FROM, OFFICE_BREAK_TO, ReasonKind.OFFICE_BREAK);
            case SEKOLAH ->
                within(hour, SCHOOL_ARRIVAL_FROM, SCHOOL_ARRIVAL_TO, ReasonKind.SCHOOL_ARRIVAL)
                        .or(() ->
                                within(hour, SCHOOL_DISMISSAL_FROM, SCHOOL_DISMISSAL_TO, ReasonKind.SCHOOL_DISMISSAL));
            case KOS, PERMUKIMAN -> hour >= EVENING_FROM ? Optional.of(ReasonKind.KOS_EVENING) : Optional.empty();
            case TAMAN ->
                DayClass.of(context.dayType()) == DayClass.WEEKEND
                        ? Optional.of(ReasonKind.PARK_WEEKEND)
                        : Optional.empty();
            default -> Optional.empty();
        };
    }

    private static Optional<ReasonKind> within(int hour, int fromHour, int toHour, ReasonKind kind) {
        return hour >= fromHour && hour < toHour ? Optional.of(kind) : Optional.empty();
    }
}
