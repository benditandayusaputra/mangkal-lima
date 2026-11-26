package id.mangkal.data;

import java.util.Map;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;

@Service
@Order(1)
public class ModelVersionRegistry implements ApplicationRunner {

    private final JdbcClient jdbc;
    private final JsonMapper json;
    private final ActiveModel model;
    private final DataVersion dataVersion;

    ModelVersionRegistry(JdbcClient jdbc, JsonMapper json, ActiveModel model, DataVersion dataVersion) {
        this.jdbc = jdbc;
        this.json = json;
        this.model = model;
        this.dataVersion = dataVersion;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments arguments) {
        Map<String, Object> params =
                Map.of("scoring", model.scoring(), "planner", model.planner(), "vehicles", model.vehicles());
        jdbc.sql("""
                insert into model_versions (id, params, data_version)
                values (:id, cast(:params as jsonb), :dataVersion)
                on conflict (id) do nothing
                """)
                .param("id", model.version())
                .param("params", json.writeValueAsString(params))
                .param("dataVersion", dataVersion.value())
                .update();
    }

    @Transactional(readOnly = true)
    public String scoredVersion() {
        return jdbc.sql("""
                        select m.id from model_versions m
                        where exists (select 1 from cell_base_score s where s.model_version = m.id)
                        order by (m.id = :active) desc, m.created_at desc
                        limit 1
                        """)
                .param("active", model.version())
                .query(String.class)
                .optional()
                .orElse(model.version());
    }

    public String dataVersion() {
        return dataVersion.value();
    }
}
