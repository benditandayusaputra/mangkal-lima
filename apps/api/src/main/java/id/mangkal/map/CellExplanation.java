package id.mangkal.map;

import id.mangkal.plan.Confidence;
import java.util.List;

public record CellExplanation(
        String cell, int score, Confidence confidence, List<String> reasons, List<ScoreComponent> components) {}
