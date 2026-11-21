package id.mangkal.report;

import java.time.LocalDate;
import java.util.UUID;

public record VisitView(UUID id, LocalDate date, VisitStatus status) {}
