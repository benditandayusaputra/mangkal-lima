package id.mangkal.plan;

import id.mangkal.geo.GeoPoint;
import id.mangkal.map.CellQuality;
import id.mangkal.plan.ContextKeys.BaseKey;
import id.mangkal.plan.ContextKeys.FeedbackKey;
import id.mangkal.plan.ContextKeys.QualityKey;
import id.mangkal.scoring.CategoryContribution;
import id.mangkal.scoring.DayClass;
import id.mangkal.scoring.DayType;
import id.mangkal.scoring.HourBucket;
import id.mangkal.scoring.ProductType;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

@Repository
class PlanningContextRepository {

    private static final TypeReference<List<CategoryContribution>> COMPONENTS = new TypeReference<>() {};

    private final JdbcClient jdbc;
    private final JsonMapper json;

    PlanningContextRepository(JdbcClient jdbc, JsonMapper json) {
        this.jdbc = jdbc;
        this.json = json;
    }

    Map<BaseKey, CellBase> baseScores(String version, ProductType product, Collection<Long> cells) {
        if (cells.isEmpty()) {
            return Map.of();
        }
        return jdbc
                .sql("""
                        select cell, day_type, hour, demand, competitors, top_components::text as components
                        from cell_base_score where model_version = :version and product = :product and cell in (:cells)
                        """)
                .param("version", version)
                .param("product", product.name())
                .param("cells", List.copyOf(cells))
                .query((rs, row) -> Map.entry(
                        new BaseKey(rs.getLong("cell"), DayType.valueOf(rs.getString("day_type")), rs.getInt("hour")),
                        new CellBase(
                                rs.getDouble("demand"),
                                rs.getDouble("competitors"),
                                json.readValue(rs.getString("components"), COMPONENTS))))
                .list()
                .stream()
                .collect(Collectors.toUnmodifiableMap(Map.Entry::getKey, Map.Entry::getValue));
    }

    Map<QualityKey, CellQuality> qualities(ProductType product, Collection<Long> cells) {
        if (cells.isEmpty()) {
            return Map.of();
        }
        return jdbc
                .sql("select cell, hour_bucket, day_class, n, mean_relative from cell_quality "
                        + "where product = :product and cell in (:cells)")
                .param("product", product.name())
                .param("cells", List.copyOf(cells))
                .query((rs, row) -> Map.entry(
                        new QualityKey(
                                rs.getLong("cell"),
                                HourBucket.valueOf(rs.getString("hour_bucket")),
                                DayClass.valueOf(rs.getString("day_class"))),
                        new CellQuality(rs.getInt("n"), rs.getDouble("mean_relative"))))
                .list()
                .stream()
                .collect(Collectors.toUnmodifiableMap(Map.Entry::getKey, Map.Entry::getValue));
    }

    Map<FeedbackKey, Integer> competitionFeedback(ProductType product, Collection<Long> cells) {
        if (cells.isEmpty()) {
            return Map.of();
        }
        return jdbc
                .sql(
                        "select cell, hour_bucket, n from competition_feedback where product = :product and cell in (:cells)")
                .param("product", product.name())
                .param("cells", List.copyOf(cells))
                .query((rs, row) -> Map.entry(
                        new FeedbackKey(rs.getLong("cell"), HourBucket.valueOf(rs.getString("hour_bucket"))),
                        rs.getInt("n")))
                .list()
                .stream()
                .collect(Collectors.toUnmodifiableMap(Map.Entry::getKey, Map.Entry::getValue));
    }

    List<OccupiedSlot> occupancy(ProductType product, LocalDate date, UUID excludedVendor) {
        return jdbc.sql("""
                        select s.cell, s.starts_at, s.ends_at from plan_stops s
                        join daily_plans p on p.id = s.plan_id and p.status = 'ACTIVE'
                        join vendors v on v.id = p.vendor_id
                        where s.route = 'MAIN' and p.plan_date = :date and v.product = :product and v.id <> :vendor
                        """)
                .param("date", date)
                .param("product", product.name())
                .param("vendor", excludedVendor)
                .query((rs, row) -> new OccupiedSlot(
                        rs.getLong("cell"),
                        rs.getObject("starts_at", OffsetDateTime.class),
                        rs.getObject("ends_at", OffsetDateTime.class)))
                .list();
    }

    List<ActiveEvent> events(OffsetDateTime from, OffsetDateTime to) {
        return jdbc.sql("""
                        select ST_Y(center::geometry) as lat, ST_X(center::geometry) as lng, radius_m, starts_at, ends_at,
                               demand_multiplier from events where starts_at < :to and ends_at > :from
                        """)
                .param("from", from)
                .param("to", to)
                .query((rs, row) -> new ActiveEvent(
                        new GeoPoint(rs.getDouble("lat"), rs.getDouble("lng")),
                        rs.getInt("radius_m"),
                        rs.getObject("starts_at", OffsetDateTime.class),
                        rs.getObject("ends_at", OffsetDateTime.class),
                        rs.getDouble("demand_multiplier")))
                .list();
    }

    ActionEffects actions(ProductType product, int flaggedCompetitors) {
        Set<UUID> lowered = new HashSet<>();
        Map<UUID, Integer> flagged = new HashMap<>();
        jdbc.sql("""
                        select stop_point_id, action from analysis_actions
                        where revoked_at is null and (product is null or product = :product)
                        """)
                .param("product", product.name())
                .query((rs, row) -> Map.entry(rs.getObject("stop_point_id", UUID.class), rs.getString("action")))
                .list()
                .forEach(action -> {
                    if ("TURUNKAN_PRIORITAS".equals(action.getValue())) {
                        lowered.add(action.getKey());
                    } else if ("TANDAI_SAINGAN".equals(action.getValue())) {
                        flagged.put(action.getKey(), flaggedCompetitors);
                    }
                });
        return new ActionEffects(lowered, flagged);
    }

    Set<LocalDate> holidays(LocalDate from, LocalDate to) {
        return Set.copyOf(jdbc.sql("select day from holidays where day between :from and :to and kind = 'LIBUR'")
                .param("from", from)
                .param("to", to)
                .query(LocalDate.class)
                .list());
    }

    Set<UUID> recentlyVisitedStops(UUID vendorId, LocalDate since) {
        return Set.copyOf(jdbc.sql("""
                        select distinct s.stop_point_id from plan_stops s join daily_plans p on p.id = s.plan_id
                        where p.vendor_id = :vendor and p.plan_date >= :since and s.route = 'MAIN'
                        """)
                .param("vendor", vendorId)
                .param("since", since)
                .query(UUID.class)
                .list());
    }
}
