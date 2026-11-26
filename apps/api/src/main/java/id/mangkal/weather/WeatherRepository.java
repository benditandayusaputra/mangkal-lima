package id.mangkal.weather;

import id.mangkal.scoring.WeatherForecast;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.core.namedparam.SqlParameterSource;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
class WeatherRepository {

    private final JdbcClient jdbc;
    private final NamedParameterJdbcTemplate batch;

    WeatherRepository(JdbcClient jdbc, NamedParameterJdbcTemplate batch) {
        this.jdbc = jdbc;
        this.batch = batch;
    }

    void upsert(String gridKey, List<HourlyWeather> hours, OffsetDateTime fetchedAt) {
        SqlParameterSource[] rows = hours.stream()
                .map(hour -> new MapSqlParameterSource(Map.of(
                        "gridKey", gridKey,
                        "hourAt", hour.hourAt(),
                        "precipMm", hour.precipitationMillimeters(),
                        "precipProb", hour.precipitationProbability(),
                        "temp", hour.temperature(),
                        "fetchedAt", fetchedAt)))
                .toArray(SqlParameterSource[]::new);
        batch.batchUpdate("""
                insert into weather_hourly (grid_key, hour_at, precip_mm, precip_prob, temp_c, fetched_at)
                values (:gridKey, :hourAt, :precipMm, :precipProb, :temp, :fetchedAt)
                on conflict (grid_key, hour_at) do update set precip_mm = excluded.precip_mm,
                    precip_prob = excluded.precip_prob, temp_c = excluded.temp_c, fetched_at = excluded.fetched_at
                """, rows);
    }

    Optional<WeatherForecast> find(String gridKey, OffsetDateTime hourAt, OffsetDateTime freshSince) {
        return jdbc.sql("""
                        select coalesce(precip_prob, 0) as prob, coalesce(precip_mm, 0) as mm from weather_hourly
                        where grid_key = :gridKey and hour_at = :hourAt and fetched_at >= :freshSince
                        """)
                .param("gridKey", gridKey)
                .param("hourAt", hourAt)
                .param("freshSince", freshSince)
                .query((rs, row) -> new WeatherForecast(rs.getDouble("prob"), rs.getDouble("mm")))
                .optional();
    }

    Map<String, WeatherForecast> findBetween(OffsetDateTime from, OffsetDateTime to, OffsetDateTime freshSince) {
        return jdbc
                .sql("""
                        select grid_key, hour_at, coalesce(precip_prob, 0) as prob, coalesce(precip_mm, 0) as mm
                        from weather_hourly
                        where hour_at >= date_trunc('hour', cast(:from as timestamptz)) and hour_at <= :to
                          and fetched_at >= :freshSince
                        """)
                .param("from", from)
                .param("to", to)
                .param("freshSince", freshSince)
                .query((rs, row) -> Map.entry(
                        WeatherOutlook.key(rs.getString("grid_key"), rs.getObject("hour_at", OffsetDateTime.class)),
                        new WeatherForecast(rs.getDouble("prob"), rs.getDouble("mm"))))
                .list()
                .stream()
                .collect(Collectors.toUnmodifiableMap(Map.Entry::getKey, Map.Entry::getValue, (left, right) -> left));
    }
}
