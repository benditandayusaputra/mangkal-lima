package id.mangkal.data;

import id.mangkal.planner.PlannerSettings;
import id.mangkal.planner.VehicleLimits;
import id.mangkal.planner.VehicleType;
import id.mangkal.scoring.BaseScoreCalculator;
import id.mangkal.scoring.ProductAffinity;
import id.mangkal.scoring.ReportWeighting;
import id.mangkal.scoring.ScoreFormula;
import id.mangkal.scoring.ScoringParameters;
import id.mangkal.scoring.TimeProfiles;
import id.mangkal.scoring.WeatherMultiplier;
import java.util.Map;
import java.util.Objects;

public record ActiveModel(
        String version,
        ScoringParameters scoring,
        TimeProfiles timeProfiles,
        ProductAffinity affinity,
        PlannerSettings planner,
        Map<VehicleType, VehicleLimits> vehicles) {

    public ActiveModel {
        vehicles = Map.copyOf(vehicles);
    }

    public VehicleLimits vehicle(VehicleType vehicle) {
        return Objects.requireNonNull(vehicles.get(vehicle), () -> "No limits configured for " + vehicle);
    }

    public ScoreFormula formula() {
        return new ScoreFormula(scoring);
    }

    public WeatherMultiplier weatherMultiplier() {
        return new WeatherMultiplier(scoring.weather());
    }

    public ReportWeighting reportWeighting() {
        return new ReportWeighting(scoring.quality());
    }

    public BaseScoreCalculator baseScoreCalculator() {
        return new BaseScoreCalculator(scoring, timeProfiles, affinity);
    }
}
