package id.mangkal.demo;

import id.mangkal.auth.AccountService;
import id.mangkal.auth.Role;
import id.mangkal.common.Jakarta;
import id.mangkal.common.SwitchableClock;
import id.mangkal.geo.GeoPoint;
import id.mangkal.plan.PlanService;
import id.mangkal.planner.VehicleType;
import id.mangkal.scoring.ProductType;
import id.mangkal.vendor.AgeGroup;
import id.mangkal.vendor.NewVendor;
import id.mangkal.vendor.VendorService;
import id.mangkal.vendor.VendorSummary;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
class DemoAccountService {

    static final String COMPANION_EMAIL = "demo:pendamping";
    static final String ADMIN_EMAIL = "demo:admin";
    static final String VENDOR_NICKNAME = "Kevin";

    private static final String COMPANION_NAME = "Vina";
    private static final String ADMIN_NAME = "Admin demo";
    private static final String VENDOR_WHATSAPP = "+6285904312300";
    private static final GeoPoint VENDOR_HOME = new GeoPoint(-6.2297, 106.8532);
    private static final int VENDOR_LOOKUP_LIMIT = 100;
    private static final LocalTime MORNING_PLAN_TIME = LocalTime.of(4, 30);

    private final AccountService accounts;
    private final VendorService vendors;
    private final PlanService plans;

    DemoAccountService(AccountService accounts, VendorService vendors, PlanService plans) {
        this.accounts = accounts;
        this.vendors = vendors;
        this.plans = plans;
    }

    UUID userFor(DemoAccount account) {
        return switch (account) {
            case COMPANION -> companion();
            case ADMIN -> accounts.ensureStaffAccount(ADMIN_EMAIL, Role.ADMIN, ADMIN_NAME);
            case VENDOR -> vendorUser();
        };
    }

    private UUID companion() {
        return accounts.ensureStaffAccount(COMPANION_EMAIL, Role.COMPANION, COMPANION_NAME);
    }

    private UUID vendorUser() {
        UUID companionId = companion();
        UUID vendorId = vendors.listForCompanion(companionId, VENDOR_LOOKUP_LIMIT, 0).items().stream()
                .filter(vendor -> vendor.nickname().equals(VENDOR_NICKNAME))
                .map(VendorSummary::id)
                .findFirst()
                .orElseGet(
                        () -> vendors.register(companionId, demoVendor(), true).id());
        LocalDate today = plans.currentDate(vendorId);
        SwitchableClock.at(
                Jakarta.at(today, MORNING_PLAN_TIME).toInstant(), () -> plans.restartIfStopped(vendorId, today));
        return vendors.userIdOf(vendorId);
    }

    private static NewVendor demoVendor() {
        return new NewVendor(
                VENDOR_NICKNAME,
                ProductType.KOPI,
                VehicleType.SEPEDA,
                AgeGroup.UNDER_60,
                VENDOR_HOME,
                "06:00",
                "14:00",
                List.of(DayOfWeek.values()),
                VENDOR_WHATSAPP,
                new NewVendor.Consents(true, false, false));
    }
}
