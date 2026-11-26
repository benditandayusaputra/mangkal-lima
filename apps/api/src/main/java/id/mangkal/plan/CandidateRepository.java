package id.mangkal.plan;

import id.mangkal.geo.GeoPoint;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
class CandidateRepository {

    private static final String WITHIN_RANGE = """
                        select s.id, s.label, ST_Y(s.geom::geometry) as lat, ST_X(s.geom::geometry) as lng, s.cell,
                               s.sheltered, p.stop_point_id is not null as partner, coalesce(c.poi_count, 0) as pois,
                               coalesce(ST_Distance(s.geom, c.center), 0) as to_center
                        from stop_points s
                        left join partner_spots p on p.stop_point_id = s.id
                        left join h3_cells c on c.cell = s.cell
                        where s.active
                          and ST_DWithin(s.geom, ST_SetSRID(ST_MakePoint(:lng, :lat), 4326)::geography, :radius)
                          and (s.capacity is null or s.capacity > (
                              select count(*) from plan_stops ps join daily_plans dp on dp.id = ps.plan_id
                              where ps.stop_point_id = s.id and ps.route = 'MAIN' and dp.status = 'ACTIVE'
                                and dp.plan_date = :date and dp.vendor_id <> :vendorId))
            """;

    private final JdbcClient jdbc;

    CandidateRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    List<StopCandidate> within(GeoPoint home, double radiusMeters, LocalDate date, UUID vendorId) {
        return jdbc.sql(WITHIN_RANGE)
                .param("lat", home.lat())
                .param("lng", home.lng())
                .param("radius", radiusMeters)
                .param("date", date)
                .param("vendorId", vendorId)
                .query((rs, row) -> new StopCandidate(
                        rs.getObject("id", UUID.class),
                        rs.getString("label"),
                        new GeoPoint(rs.getDouble("lat"), rs.getDouble("lng")),
                        rs.getLong("cell"),
                        rs.getBoolean("sheltered"),
                        rs.getBoolean("partner"),
                        rs.getInt("pois"),
                        rs.getDouble("to_center")))
                .list();
    }
}
