package id.mangkal.admin;

import id.mangkal.geo.GeoPoint;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
class EventRepository {

    private static final String COLUMNS = """
            select id, name, ST_Y(center::geometry) as lat, ST_X(center::geometry) as lng, radius_m, starts_at, ends_at,
                   demand_multiplier from events
            """;

    private final JdbcClient jdbc;

    EventRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    List<EventView> page(int limit, int offset) {
        return jdbc.sql(COLUMNS + " order by starts_at desc limit :limit offset :offset")
                .param("limit", limit)
                .param("offset", offset)
                .query(this::toView)
                .list();
    }

    long count() {
        return jdbc.sql("select count(*) from events").query(Long.class).single();
    }

    Optional<EventView> find(UUID id) {
        return jdbc.sql(COLUMNS + " where id = :id")
                .param("id", id)
                .query(this::toView)
                .optional();
    }

    void upsert(UUID id, EventRequest request, UUID actorId) {
        jdbc.sql("""
                insert into events (id, name, center, radius_m, starts_at, ends_at, demand_multiplier, created_by)
                values (:id, :name, ST_SetSRID(ST_MakePoint(:lng, :lat), 4326)::geography, :radius, :startsAt, :endsAt,
                        :multiplier, :actor)
                on conflict (id) do update set name = excluded.name, center = excluded.center,
                    radius_m = excluded.radius_m, starts_at = excluded.starts_at, ends_at = excluded.ends_at,
                    demand_multiplier = excluded.demand_multiplier
                """)
                .param("id", id)
                .param("name", request.name().strip())
                .param("lat", request.center().lat())
                .param("lng", request.center().lng())
                .param("radius", request.radiusM())
                .param("startsAt", request.startsAt())
                .param("endsAt", request.endsAt())
                .param("multiplier", request.demandMultiplier())
                .param("actor", actorId)
                .update();
    }

    int delete(UUID id) {
        return jdbc.sql("delete from events where id = :id").param("id", id).update();
    }

    private EventView toView(ResultSet rs, int row) throws SQLException {
        return new EventView(
                rs.getObject("id", UUID.class),
                rs.getString("name"),
                new GeoPoint(rs.getDouble("lat"), rs.getDouble("lng")),
                rs.getInt("radius_m"),
                rs.getObject("starts_at", OffsetDateTime.class),
                rs.getObject("ends_at", OffsetDateTime.class),
                rs.getDouble("demand_multiplier"));
    }
}
