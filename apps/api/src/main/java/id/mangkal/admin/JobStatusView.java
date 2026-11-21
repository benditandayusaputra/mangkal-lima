package id.mangkal.admin;

import java.time.OffsetDateTime;
import org.jspecify.annotations.Nullable;

public record JobStatusView(String name, @Nullable OffsetDateTime lastRunAt, String status) {}
