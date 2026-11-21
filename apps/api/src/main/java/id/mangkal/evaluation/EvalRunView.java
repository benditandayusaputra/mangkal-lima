package id.mangkal.evaluation;

import java.time.OffsetDateTime;
import java.util.Map;
import java.util.UUID;

public record EvalRunView(UUID id, String modelVersion, Map<String, Double> metrics, OffsetDateTime createdAt) {}
