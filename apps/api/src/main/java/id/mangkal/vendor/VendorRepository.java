package id.mangkal.vendor;

import id.mangkal.common.Ids;
import id.mangkal.geo.GeoPoint;
import id.mangkal.plan.PlanStatus;
import id.mangkal.planner.VehicleType;
import id.mangkal.scoring.ProductType;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.jspecify.annotations.Nullable;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
class VendorRepository {

    private static final String COLUMNS = """
            select v.id, v.user_id, v.nickname, v.product, v.vehicle, v.age_group, ST_Y(v.home::geometry) as lat,
                   ST_X(v.home::geometry) as lng, v.work_start, v.work_end, v.work_days, v.wa_phone_e164,
                   v.send_to_companion, v.reminders_enabled, v.trial_opt_in, v.status
            from vendors v
            """;

    private final JdbcClient jdbc;

    VendorRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    Optional<VendorRecord> find(UUID id) {
        return jdbc.sql(COLUMNS + " where v.id = :id and v.status <> 'DELETED'")
                .param("id", id)
                .query(this::toVendor)
                .optional();
    }

    Optional<VendorRecord> findForCompanion(UUID id, UUID companionId) {
        return jdbc.sql(COLUMNS + """
                         join companion_links l on l.vendor_id = v.id
                        where v.id = :id and l.companion_id = :companion and v.status <> 'DELETED'
                        """)
                .param("id", id)
                .param("companion", companionId)
                .query(this::toVendor)
                .optional();
    }

    List<VendorSummaryRow> listForCompanion(UUID companionId, LocalDate today, int limit, int offset) {
        return jdbc.sql("""
                        select v.id, v.user_id, v.nickname, v.product, v.vehicle,
                               (select p.status from daily_plans p where p.vendor_id = v.id and p.plan_date = :today
                                order by (p.status = 'ACTIVE') desc, p.version desc limit 1) as today_status
                        from vendors v join companion_links l on l.vendor_id = v.id
                        where l.companion_id = :companion and v.status <> 'DELETED'
                        order by v.nickname limit :limit offset :offset
                        """)
                .param("companion", companionId)
                .param("today", today)
                .param("limit", limit)
                .param("offset", offset)
                .query((rs, row) -> new VendorSummaryRow(
                        rs.getObject("id", UUID.class),
                        rs.getObject("user_id", UUID.class),
                        rs.getString("nickname"),
                        ProductType.valueOf(rs.getString("product")),
                        VehicleType.valueOf(rs.getString("vehicle")),
                        statusOf(rs.getString("today_status"))))
                .list();
    }

    long countForCompanion(UUID companionId) {
        return jdbc.sql("""
                        select count(*) from vendors v join companion_links l on l.vendor_id = v.id
                        where l.companion_id = :companion and v.status <> 'DELETED'
                        """).param("companion", companionId).query(Long.class).single();
    }

    void insert(VendorRecord vendor, long homeCell, boolean isDemo) {
        jdbc.sql("""
                insert into vendors (id, user_id, nickname, product, vehicle, age_group, home, home_cell, work_start,
                                     work_end, work_days, wa_phone_e164, send_to_companion, reminders_enabled,
                                     trial_opt_in, status, is_demo)
                values (:id, :user, :nickname, :product, :vehicle, :ageGroup,
                        ST_SetSRID(ST_MakePoint(:lng, :lat), 4326)::geography, :homeCell, :workStart, :workEnd,
                        :workDays, :phone, :sendToCompanion, :reminders, :trial, 'ACTIVE', :demo)
                """)
                .paramSource(VendorParameters.of(vendor, homeCell).addValue("demo", isDemo))
                .update();
    }

    void update(VendorRecord vendor, long homeCell, OffsetDateTime now) {
        jdbc.sql("""
                update vendors set nickname = :nickname, product = :product, vehicle = :vehicle, age_group = :ageGroup,
                    home = ST_SetSRID(ST_MakePoint(:lng, :lat), 4326)::geography, home_cell = :homeCell,
                    work_start = :workStart, work_end = :workEnd, work_days = :workDays, wa_phone_e164 = :phone,
                    send_to_companion = :sendToCompanion, reminders_enabled = :reminders, trial_opt_in = :trial,
                    updated_at = :now
                where id = :id
                """)
                .paramSource(VendorParameters.of(vendor, homeCell).addValue("now", now))
                .update();
    }

    void linkCompanion(UUID companionId, UUID vendorId) {
        jdbc.sql(
                        "insert into companion_links (companion_id, vendor_id) values (:companion, :vendor) on conflict do nothing")
                .param("companion", companionId)
                .param("vendor", vendorId)
                .update();
    }

    void grantConsent(UUID vendorId, String kind, @Nullable UUID grantedBy, OffsetDateTime at) {
        jdbc.sql("""
                insert into consents (id, vendor_id, kind, granted_by, granted_at)
                values (:id, :vendor, :kind, :grantedBy, :at)
                """)
                .param("id", Ids.newId())
                .param("vendor", vendorId)
                .param("kind", kind)
                .param("grantedBy", grantedBy)
                .param("at", at)
                .update();
    }

    void revokeConsent(UUID vendorId, String kind, OffsetDateTime at) {
        jdbc.sql(
                        "update consents set revoked_at = :at where vendor_id = :vendor and kind = :kind and revoked_at is null")
                .param("vendor", vendorId)
                .param("kind", kind)
                .param("at", at)
                .update();
    }

    boolean hasConsent(UUID vendorId, String kind) {
        return jdbc.sql("""
                        select exists (select 1 from consents where vendor_id = :vendor and kind = :kind
                                       and revoked_at is null)
                        """)
                .param("vendor", vendorId)
                .param("kind", kind)
                .query(Boolean.class)
                .single();
    }

    boolean isInServiceArea(long cell) {
        return jdbc.sql("select exists (select 1 from h3_cells where cell = :cell and in_service_area)")
                .param("cell", cell)
                .query(Boolean.class)
                .single();
    }

    boolean hasServiceCells() {
        return jdbc.sql("select exists (select 1 from h3_cells)")
                .query(Boolean.class)
                .single();
    }

    private VendorRecord toVendor(ResultSet rs, int row) throws SQLException {
        return new VendorRecord(
                rs.getObject("id", UUID.class),
                rs.getObject("user_id", UUID.class),
                rs.getString("nickname"),
                ProductType.valueOf(rs.getString("product")),
                VehicleType.valueOf(rs.getString("vehicle")),
                AgeGroup.valueOf(rs.getString("age_group")),
                new GeoPoint(rs.getDouble("lat"), rs.getDouble("lng")),
                rs.getObject("work_start", LocalTime.class),
                rs.getObject("work_end", LocalTime.class),
                rs.getInt("work_days"),
                rs.getString("wa_phone_e164"),
                rs.getBoolean("send_to_companion"),
                rs.getBoolean("reminders_enabled"),
                rs.getBoolean("trial_opt_in"),
                VendorStatus.valueOf(rs.getString("status")));
    }

    private static @Nullable PlanStatus statusOf(@Nullable String status) {
        return status == null ? null : PlanStatus.valueOf(status);
    }

    record VendorSummaryRow(
            UUID id,
            @Nullable UUID userId,
            String nickname,
            ProductType product,
            VehicleType vehicle,
            @Nullable PlanStatus todayStatus) {}
}
