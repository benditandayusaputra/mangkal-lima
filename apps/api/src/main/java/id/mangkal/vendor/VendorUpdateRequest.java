package id.mangkal.vendor;

import id.mangkal.common.Patterns;
import id.mangkal.geo.GeoPoint;
import id.mangkal.planner.VehicleType;
import id.mangkal.scoring.ProductType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.DayOfWeek;
import java.util.List;
import org.jspecify.annotations.Nullable;

public record VendorUpdateRequest(
        @Nullable @Size(min = 1, max = 40) String nickname,
        @Nullable ProductType product,
        @Nullable VehicleType vehicle,
        @Nullable AgeGroup ageGroup,
        @Nullable @Valid GeoPoint home,
        @Nullable @Pattern(regexp = Patterns.CLOCK_TIME) String workStart,
        @Nullable @Pattern(regexp = Patterns.CLOCK_TIME) String workEnd,
        @Nullable @Size(min = 1, max = 7) List<DayOfWeek> workDays,
        @Nullable @Pattern(regexp = Patterns.PHONE_E164) String waPhone,
        @Nullable Boolean sendToCompanion,
        @Nullable Boolean remindersEnabled,
        @Nullable Boolean trialOptIn,
        @Nullable Boolean removeWaPhone,
        @Nullable Boolean consentWhatsapp) {}
