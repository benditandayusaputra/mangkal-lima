package id.mangkal.admin;

import id.mangkal.common.Jakarta;
import id.mangkal.geo.GeoPoint;
import id.mangkal.geo.StopPointKind;
import id.mangkal.geo.StopPointSource;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.jspecify.annotations.Nullable;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
class StopPointRepository {

    private static final String STOP_COLUMNS = """
            select s.id, s.kind, s.label, ST_Y(s.geom::geometry) as lat, ST_X(s.geom::geometry) as lng, s.sheltered,
                   s.capacity, s.source, s.active from stop_points s
            """;
    private static final String PARTNER_COLUMNS = """
            select s.id, s.label, ST_Y(s.geom::geometry) as lat, ST_X(s.geom::geometry) as lng, s.active,
                   s.sheltered, s.capacity, p.owner_name, p.contact, p.open_from, p.open_to, p.fee_per_day, p.note
            from stop_points s join partner_spots p on p.stop_point_id = s.id
            """;

    private final JdbcClient jdbc;

    StopPointRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    List<StopPointView> page(int limit, int offset) {
        return jdbc.sql(STOP_COLUMNS + " order by s.active desc, s.label limit :limit offset :offset")
                .param("limit", limit)
                .param("offset", offset)
                .query(this::toStop)
                .list();
    }

    long count() {
        return jdbc.sql("select count(*) from stop_points").query(Long.class).single();
    }

    Optional<StopPointView> find(UUID id) {
        return jdbc.sql(STOP_COLUMNS + " where s.id = :id")
                .param("id", id)
                .query(this::toStop)
                .optional();
    }

    boolean cellExists(long cell) {
        return jdbc.sql("select exists (select 1 from h3_cells where cell = :cell)")
                .param("cell", cell)
                .query(Boolean.class)
                .single();
    }

    void upsertStop(UUID id, StopPointRequest request, long cell) {
        jdbc.sql("""
                insert into stop_points (id, kind, label, geom, cell, sheltered, capacity, source, active)
                values (:id, :kind, :label, ST_SetSRID(ST_MakePoint(:lng, :lat), 4326)::geography, :cell, :sheltered,
                        :capacity, 'ADMIN', :active)
                on conflict (id) do update set kind = excluded.kind, label = excluded.label, geom = excluded.geom,
                    cell = excluded.cell, sheltered = excluded.sheltered, capacity = excluded.capacity,
                    active = excluded.active
                """)
                .param("id", id)
                .param("kind", request.kind().name())
                .param("label", request.label().strip())
                .param("lat", request.location().lat())
                .param("lng", request.location().lng())
                .param("cell", cell)
                .param("sheltered", request.sheltered())
                .param("capacity", request.capacity())
                .param("active", request.active())
                .update();
    }

    int deactivate(UUID id) {
        return jdbc.sql("update stop_points set active = false where id = :id")
                .param("id", id)
                .update();
    }

    List<PartnerView> partners(int limit, int offset) {
        return jdbc.sql(PARTNER_COLUMNS + " order by s.label limit :limit offset :offset")
                .param("limit", limit)
                .param("offset", offset)
                .query(this::toPartner)
                .list();
    }

    long countPartners() {
        return jdbc.sql("select count(*) from partner_spots").query(Long.class).single();
    }

    Optional<PartnerView> findPartner(UUID id) {
        return jdbc.sql(PARTNER_COLUMNS + " where s.id = :id")
                .param("id", id)
                .query(this::toPartner)
                .optional();
    }

    void upsertPartner(UUID stopPointId, PartnerRequest request) {
        jdbc.sql("""
                insert into partner_spots (stop_point_id, owner_name, contact, open_from, open_to, fee_per_day, note)
                values (:id, :owner, :contact, :openFrom, :openTo, :fee, :note)
                on conflict (stop_point_id) do update set owner_name = excluded.owner_name, contact = excluded.contact,
                    open_from = excluded.open_from, open_to = excluded.open_to, fee_per_day = excluded.fee_per_day,
                    note = excluded.note
                """)
                .param("id", stopPointId)
                .param("owner", request.ownerName().strip())
                .param("contact", request.contact())
                .param("openFrom", time(request.openFrom()))
                .param("openTo", time(request.openTo()))
                .param("fee", request.feePerDay())
                .param("note", request.note())
                .update();
    }

    int deletePartner(UUID stopPointId) {
        return jdbc.sql("delete from partner_spots where stop_point_id = :id")
                .param("id", stopPointId)
                .update();
    }

    private StopPointView toStop(ResultSet rs, int row) throws SQLException {
        return new StopPointView(
                rs.getObject("id", UUID.class),
                StopPointKind.valueOf(rs.getString("kind")),
                rs.getString("label"),
                new GeoPoint(rs.getDouble("lat"), rs.getDouble("lng")),
                rs.getBoolean("sheltered"),
                rs.getObject("capacity", Integer.class),
                StopPointSource.valueOf(rs.getString("source")),
                rs.getBoolean("active"));
    }

    private PartnerView toPartner(ResultSet rs, int row) throws SQLException {
        LocalTime openFrom = rs.getObject("open_from", LocalTime.class);
        LocalTime openTo = rs.getObject("open_to", LocalTime.class);
        return new PartnerView(
                rs.getObject("id", UUID.class),
                rs.getString("label"),
                new GeoPoint(rs.getDouble("lat"), rs.getDouble("lng")),
                rs.getBoolean("sheltered"),
                rs.getObject("capacity", Integer.class),
                rs.getString("owner_name"),
                rs.getString("contact"),
                openFrom == null ? null : Jakarta.clockTime(openFrom),
                openTo == null ? null : Jakarta.clockTime(openTo),
                rs.getObject("fee_per_day", Integer.class),
                rs.getString("note"),
                rs.getBoolean("active"));
    }

    private static @Nullable LocalTime time(@Nullable String clockTime) {
        return clockTime == null ? null : Jakarta.parseClockTime(clockTime);
    }
}
