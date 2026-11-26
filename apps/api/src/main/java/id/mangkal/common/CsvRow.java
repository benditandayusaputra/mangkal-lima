package id.mangkal.common;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public record CsvRow(int line, Map<String, Integer> columns, List<String> values) {

    public CsvRow {
        columns = Map.copyOf(columns);
        values = List.copyOf(values);
    }

    public String required(String column) {
        return optional(column).orElseThrow(() -> new IllegalArgumentException("Kolom " + column + " kosong"));
    }

    public Optional<String> optional(String column) {
        Integer index = columns.get(column);
        if (index == null || index >= values.size()) {
            return Optional.empty();
        }
        String value = values.get(index).strip();
        return value.isEmpty() ? Optional.empty() : Optional.of(value);
    }

    public double number(String column) {
        return Double.parseDouble(required(column));
    }

    public int integer(String column) {
        return Integer.parseInt(required(column));
    }
}
