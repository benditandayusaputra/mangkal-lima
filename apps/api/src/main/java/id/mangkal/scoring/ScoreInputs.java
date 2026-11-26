package id.mangkal.scoring;

public record ScoreInputs(
        double demand,
        double competitors,
        double occupancy,
        double weatherMultiplier,
        double eventMultiplier,
        double qualityHat) {

    public ScoreInputs withCompetitors(double extraCompetitors) {
        return new ScoreInputs(
                demand, competitors + extraCompetitors, occupancy, weatherMultiplier, eventMultiplier, qualityHat);
    }
}
