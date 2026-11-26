package id.mangkal.plan;

import id.mangkal.geo.GeoPoint;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
class ReplanTargets {

    private static final String ACTIVE_TODAY = """
            select distinct p.vendor_id from daily_plans p join vendors v on v.id = p.vendor_id
            left join h3_cells c on c.cell = v.home_cell
            where p.status = 'ACTIVE' and p.plan_date = :date
            """;

    private final JdbcClient jdbc;

    ReplanTargets(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    List<UUID> all(LocalDate date) {
        return jdbc.sql(ACTIVE_TODAY).param("date", date).query(UUID.class).list();
    }

    List<UUID> inArea(LocalDate date, String area) {
        return jdbc.sql(ACTIVE_TODAY + " and c.kelurahan ilike :area")
                .param("date", date)
                .param("area", area)
                .query(UUID.class)
                .list();
    }

    List<UUID> near(LocalDate date, GeoPoint center, int radiusMeters, OffsetDateTime until) {
        return jdbc.sql("""
                        select distinct p.vendor_id from daily_plans p
                        join plan_stops s on s.plan_id = p.id and s.route = 'MAIN'
                        join stop_points sp on sp.id = s.stop_point_id
                        where p.status = 'ACTIVE' and p.plan_date = :date and s.starts_at < :until
                          and ST_DWithin(sp.geom, ST_SetSRID(ST_MakePoint(:lng, :lat), 4326)::geography, :radius)
                        """)
                .param("date", date)
                .param("until", until)
                .param("lat", center.lat())
                .param("lng", center.lng())
                .param("radius", radiusMeters)
                .query(UUID.class)
                .list();
    }

    List<UpcomingStop> upcoming(LocalDate date, OffsetDateTime now) {
        return jdbc.sql("""
                        select p.vendor_id, ST_Y(sp.geom::geometry) as lat, ST_X(sp.geom::geometry) as lng, sp.sheltered,
                               s.starts_at, coalesce((s.components ->> 'weatherMultiplier')::float8, 1) as multiplier
                        from daily_plans p join plan_stops s on s.plan_id = p.id and s.route = 'MAIN'
                        join stop_points sp on sp.id = s.stop_point_id
                        where p.status = 'ACTIVE' and p.plan_date = :date and s.starts_at > :now
                        """)
                .param("date", date)
                .param("now", now)
                .query((rs, row) -> new UpcomingStop(
                        rs.getObject("vendor_id", UUID.class),
                        new GeoPoint(rs.getDouble("lat"), rs.getDouble("lng")),
                        rs.getBoolean("sheltered"),
                        rs.getObject("starts_at", OffsetDateTime.class),
                        rs.getDouble("multiplier")))
                .list();
    }

    record UpcomingStop(
            UUID vendorId, GeoPoint location, boolean isSheltered, OffsetDateTime startsAt, double multiplier) {}
}
