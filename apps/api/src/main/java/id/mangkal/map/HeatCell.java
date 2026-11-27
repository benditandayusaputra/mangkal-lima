package id.mangkal.map;

import org.jspecify.annotations.Nullable;

public record HeatCell(String cell, int score, @Nullable String kelurahan) {}
