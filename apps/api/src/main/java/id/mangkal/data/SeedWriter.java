package id.mangkal.data;

import id.mangkal.common.CsvReader;
import id.mangkal.common.CsvRow;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.core.namedparam.SqlParameterSource;
import org.springframework.stereotype.Component;

@Component
class SeedWriter {

    static final int BATCH_SIZE = 500;

    private final NamedParameterJdbcTemplate jdbc;

    SeedWriter(NamedParameterJdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    int write(Path file, String sql, Function<CsvRow, Map<String, Object>> mapper) {
        if (!Files.isRegularFile(file)) {
            return 0;
        }
        List<SqlParameterSource> batch = new ArrayList<>(BATCH_SIZE);
        int[] written = {0};
        try (var reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            CsvReader.forEachRow(reader, row -> {
                batch.add(new MapSqlParameterSource(mapper.apply(row)));
                if (batch.size() == BATCH_SIZE) {
                    written[0] += flush(sql, batch);
                }
            });
        } catch (IOException exception) {
            throw new UncheckedIOException("Seed file could not be read: " + file, exception);
        }
        return written[0] + flush(sql, batch);
    }

    private int flush(String sql, List<SqlParameterSource> batch) {
        if (batch.isEmpty()) {
            return 0;
        }
        jdbc.batchUpdate(sql, batch.toArray(SqlParameterSource[]::new));
        int size = batch.size();
        batch.clear();
        return size;
    }
}
