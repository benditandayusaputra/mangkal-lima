package id.mangkal.common;

import java.util.List;

public record PageView<T>(List<T> items, long total) {}
