package id.mangkal.planner;

public record PlannerSettings(
        int slotMinutes,
        int maxSlots,
        int minStaySlots,
        double moveCostShare,
        int candidateLimit,
        double trialMaxLossShare,
        int trialLookbackDays,
        double replanWeatherDelta,
        double roadFactor) {}
