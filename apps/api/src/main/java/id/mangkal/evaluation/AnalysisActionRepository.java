package id.mangkal.evaluation;

import id.mangkal.scoring.ProductType;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
class AnalysisActionRepository {

    private static final String COLUMNS =
            "select id, stop_point_id, product, action, note, created_at, revoked_at from analysis_actions ";

    private final JdbcClient jdbc;

    AnalysisActionRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    List<AnalysisActionView> page(int limit, int offset) {
        return jdbc.sql(COLUMNS + " order by created_at desc limit :limit offset :offset")
                .param("limit", limit)
                .param("offset", offset)
                .query(this::toView)
                .list();
    }

    long count() {
        return jdbc.sql("select count(*) from analysis_actions")
                .query(Long.class)
                .single();
    }

    boolean stopExists(UUID stopPointId) {
        return jdbc.sql("select exists (select 1 from stop_points where id = :id)")
                .param("id", stopPointId)
                .query(Boolean.class)
                .single();
    }

    void insert(UUID id, UUID actorId, AnalysisActionRequest request, OffsetDateTime now) {
        jdbc.sql("""
                insert into analysis_actions (id, stop_point_id, product, action, note, actor_id, created_at)
                values (:id, :stop, :product, :action, :note, :actor, :now)
                """)
                .param("id", id)
                .param("stop", request.stopPointId())
                .param(
                        "product",
                        request.product() == null ? null : request.product().name())
                .param("action", request.action().name())
                .param("note", request.note())
                .param("actor", actorId)
                .param("now", now)
                .update();
    }

    Optional<AnalysisActionView> find(UUID id) {
        return jdbc.sql(COLUMNS + " where id = :id")
                .param("id", id)
                .query(this::toView)
                .optional();
    }

    int revoke(UUID id, OffsetDateTime now) {
        return jdbc.sql("update analysis_actions set revoked_at = :now where id = :id and revoked_at is null")
                .param("id", id)
                .param("now", now)
                .update();
    }

    private AnalysisActionView toView(ResultSet rs, int row) throws SQLException {
        String product = rs.getString("product");
        return new AnalysisActionView(
                rs.getObject("id", UUID.class),
                rs.getObject("stop_point_id", UUID.class),
                product == null ? null : ProductType.valueOf(product),
                AnalysisActionType.valueOf(rs.getString("action")),
                rs.getString("note"),
                rs.getObject("created_at", OffsetDateTime.class),
                rs.getObject("revoked_at", OffsetDateTime.class));
    }
}
