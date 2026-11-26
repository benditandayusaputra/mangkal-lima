package id.mangkal.evaluation;

import id.mangkal.common.CsvReader;
import id.mangkal.common.CsvRow;
import id.mangkal.common.ImportProblem;
import id.mangkal.geo.GeoPoint;
import id.mangkal.scoring.ProductType;
import java.io.Reader;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

final class InterviewParser {

    private static final int MAX_HOUR = 24;

    private InterviewParser() {}

    static ParsedInterviews parse(Reader source) {
        List<InterviewRow> rows = new ArrayList<>();
        List<ImportProblem> problems = new ArrayList<>();
        CsvReader.forEachRow(source, row -> {
            try {
                rows.add(toInterview(row));
            } catch (IllegalArgumentException | DateTimeParseException exception) {
                problems.add(new ImportProblem(row.line(), String.valueOf(exception.getMessage())));
            }
        });
        return new ParsedInterviews(rows, problems);
    }

    private static InterviewRow toInterview(CsvRow row) {
        int hourFrom = row.integer("hour_from");
        int hourTo = row.integer("hour_to");
        if (hourFrom < 0 || hourTo > MAX_HOUR || hourFrom >= hourTo) {
            throw new IllegalArgumentException("Jam wawancara tidak valid");
        }
        GeoPoint spot = new GeoPoint(row.number("lat"), row.number("lng"));
        return new InterviewRow(
                LocalDate.parse(row.required("interviewed_on")),
                row.required("respondent_code"),
                ProductType.valueOf(row.required("product")),
                row.required("vehicle"),
                row.required("age_group"),
                spot,
                hourFrom,
                hourTo,
                InterviewLabel.valueOf(row.required("label")),
                row.optional("reason").orElse(null));
    }

    record ParsedInterviews(List<InterviewRow> rows, List<ImportProblem> problems) {

        ParsedInterviews {
            rows = List.copyOf(rows);
            problems = List.copyOf(problems);
        }
    }
}
