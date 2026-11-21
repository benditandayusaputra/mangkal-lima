package id.mangkal.common;

import java.util.List;

public record ImportResult(int imported, List<ImportProblem> problems) {}
