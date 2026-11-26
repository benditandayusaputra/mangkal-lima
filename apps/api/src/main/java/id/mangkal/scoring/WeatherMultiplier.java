package id.mangkal.scoring;

public final class WeatherMultiplier {

    private final ScoringParameters.Weather parameters;

    public WeatherMultiplier(ScoringParameters.Weather parameters) {
        this.parameters = parameters;
    }

    public double of(WeatherForecast forecast, boolean isSheltered) {
        if (isHeavyRain(forecast)) {
            return isSheltered ? parameters.shelteredHeavyRainMultiplier() : parameters.heavyRainMultiplier();
        }
        if (forecast.precipitationProbability() >= parameters.lightRainProbability()) {
            return isSheltered ? parameters.shelteredLightRainMultiplier() : parameters.lightRainMultiplier();
        }
        return 1;
    }

    public boolean isRainy(WeatherForecast forecast) {
        return forecast.precipitationProbability() >= parameters.lightRainProbability();
    }

    private boolean isHeavyRain(WeatherForecast forecast) {
        return forecast.precipitationProbability() >= parameters.heavyRainProbability()
                || forecast.precipitationMillimeters() >= parameters.heavyRainMillimeters();
    }
}
