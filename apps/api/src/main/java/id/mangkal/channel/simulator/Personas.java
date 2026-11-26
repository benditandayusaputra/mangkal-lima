package id.mangkal.channel.simulator;

import id.mangkal.geo.GeoPoint;
import id.mangkal.planner.VehicleType;
import id.mangkal.scoring.ProductType;
import id.mangkal.vendor.AgeGroup;
import id.mangkal.vendor.NewVendor;
import java.time.DayOfWeek;
import java.util.Arrays;

final class Personas {

    private static final GeoPoint TEBET_NORTH = new GeoPoint(-6.2263, 106.8530);
    private static final GeoPoint TEBET_SOUTH = new GeoPoint(-6.2370, 106.8560);
    private static final GeoPoint KEBAYORAN_BARU = new GeoPoint(-6.2440, 106.7990);

    private static final Persona DARTO = new Persona(
            "Pak Darto", ProductType.KOPI, VehicleType.SEPEDA, TEBET_NORTH, AgeGroup.AGE_60_PLUS, "06:00", "14:00");
    private static final Persona NARTI = new Persona(
            "Bu Narti", ProductType.JAJANAN, VehicleType.GEROBAK, TEBET_SOUTH, AgeGroup.AGE_60_PLUS, "06:00", "12:00");
    private static final Persona RIAN = new Persona(
            "Mas Rian", ProductType.KOPI, VehicleType.MOTOR, KEBAYORAN_BARU, AgeGroup.UNDER_60, "07:00", "16:00");

    static NewVendor of(SimPersona persona) {
        return vendor(
                switch (persona) {
                    case PAK_DARTO -> DARTO;
                    case BU_NARTI -> NARTI;
                    case MAS_RIAN -> RIAN;
                });
    }

    private Personas() {}

    private static NewVendor vendor(Persona persona) {
        return new NewVendor(
                persona.nickname(),
                persona.product(),
                persona.vehicle(),
                persona.ageGroup(),
                persona.home(),
                persona.workStart(),
                persona.workEnd(),
                Arrays.asList(DayOfWeek.values()),
                null,
                new NewVendor.Consents(false, false, false));
    }

    private record Persona(
            String nickname,
            ProductType product,
            VehicleType vehicle,
            GeoPoint home,
            AgeGroup ageGroup,
            String workStart,
            String workEnd) {}
}
