package id.mangkal.data;

import id.mangkal.planner.PlannerSettings;
import id.mangkal.planner.VehicleLimits;
import id.mangkal.planner.VehicleType;
import id.mangkal.scoring.ScoringParameters;
import java.util.Map;

record ModelDefinition(
        ScoringParameters.Demand demand,
        ScoringParameters.Competition competition,
        ScoringParameters.Quality quality,
        ScoringParameters.Weather weather,
        ScoringParameters.Actions actions,
        PlannerSettings planner,
        Map<VehicleType, VehicleLimits> vehicles) {

    ScoringParameters scoring() {
        return new ScoringParameters(demand, competition, quality, weather, actions);
    }
}
