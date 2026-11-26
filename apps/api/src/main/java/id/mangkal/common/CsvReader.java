package id.mangkal.common;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

public final class CsvReader {

    private static final char QUOTE = '"';
    private static final char SEPARATOR = ',';

    private CsvReader() {}

    public static void forEachRow(Reader source, Consumer<CsvRow> consumer) {
        try (BufferedReader reader = new BufferedReader(source)) {
            String header = reader.readLine();
            if (header == null) {
                return;
            }
            Map<String, Integer> columns = indexColumns(split(header.strip()));
            int line = 1;
            for (String row = reader.readLine(); row != null; row = reader.readLine()) {
                line++;
                if (!row.isBlank()) {
                    consumer.accept(new CsvRow(line, columns, split(row)));
                }
            }
        } catch (IOException exception) {
            throw new UncheckedIOException("CSV could not be read", exception);
        }
    }

    static List<String> split(String row) {
        List<String> values = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean isQuoted = false;
        for (int index = 0; index < row.length(); index++) {
            char character = row.charAt(index);
            if (character == QUOTE && isQuoted && index + 1 < row.length() && row.charAt(index + 1) == QUOTE) {
                current.append(QUOTE);
                index++;
            } else if (character == QUOTE) {
                isQuoted = !isQuoted;
            } else if (character == SEPARATOR && !isQuoted) {
                values.add(current.toString());
                current.setLength(0);
            } else {
                current.append(character);
            }
        }
        values.add(current.toString());
        return values;
    }

    private static Map<String, Integer> indexColumns(List<String> header) {
        Map<String, Integer> columns = new HashMap<>();
        for (int index = 0; index < header.size(); index++) {
            columns.put(header.get(index).strip(), index);
        }
        return columns;
    }
}
