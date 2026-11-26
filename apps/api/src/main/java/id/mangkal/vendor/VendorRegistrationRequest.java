package id.mangkal.vendor;

import id.mangkal.common.Patterns;
import id.mangkal.geo.GeoPoint;
import id.mangkal.planner.VehicleType;
import id.mangkal.scoring.ProductType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.DayOfWeek;
import java.util.List;
import org.jspecify.annotations.Nullable;

public record VendorRegistrationRequest(
        @NotBlank @Size(max = 40) String nickname,
        @NotNull ProductType product,
        @NotNull VehicleType vehicle,
        @NotNull AgeGroup ageGroup,
        @NotNull @Valid GeoPoint home,
        @NotBlank @Pattern(regexp = Patterns.CLOCK_TIME) String workStart,
        @NotBlank @Pattern(regexp = Patterns.CLOCK_TIME) String workEnd,
        @NotEmpty @Size(max = 7) List<DayOfWeek> workDays,
        @Nullable @Pattern(regexp = Patterns.PHONE_E164) String waPhone,
        boolean sendToCompanion,
        @AssertTrue boolean consentDataProcessing,
        boolean consentWhatsapp,
        boolean consentPilotStudy) {}
