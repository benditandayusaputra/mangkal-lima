package id.mangkal.report;

import id.mangkal.scoring.ProductType;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

record ReportStop(
        UUID stopId,
        UUID vendorId,
        UUID stopPointId,
        LocalDate date,
        long cell,
        OffsetDateTime startsAt,
        OffsetDateTime endsAt,
        ProductType product,
        double vendorBaseline) {}
