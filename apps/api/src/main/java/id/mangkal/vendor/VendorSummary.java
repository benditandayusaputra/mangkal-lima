package id.mangkal.vendor;

import id.mangkal.plan.PlanStatus;
import id.mangkal.planner.VehicleType;
import id.mangkal.scoring.ProductType;
import java.util.UUID;
import org.jspecify.annotations.Nullable;

public record VendorSummary(
        UUID id,
        String nickname,
        ProductType product,
        VehicleType vehicle,
        @Nullable PlanStatus todayStatus,
        boolean hasPasskey) {}
