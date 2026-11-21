package id.mangkal.admin;

import java.util.List;
import org.jspecify.annotations.Nullable;

public record AdminMetrics(
        int activeVendors,
        int reportsToday,
        int messagesSentToday,
        @Nullable Double latestM1,
        @Nullable Double latestM2,
        List<JobStatusView> jobs) {}
