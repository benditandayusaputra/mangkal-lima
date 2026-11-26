package id.mangkal.scoring;

public record WeatherForecast(double precipitationProbability, double precipitationMillimeters) {

    public static WeatherForecast unknown() {
        return new WeatherForecast(0, 0);
    }
}
