package id.mangkal.weather;

import java.time.OffsetDateTime;

record HourlyWeather(
        OffsetDateTime hourAt, double precipitationMillimeters, int precipitationProbability, double temperature) {}
