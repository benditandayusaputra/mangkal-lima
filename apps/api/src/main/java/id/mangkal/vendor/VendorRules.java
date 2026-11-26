package id.mangkal.vendor;

import id.mangkal.common.ApiException;
import id.mangkal.common.ErrorCode;
import id.mangkal.common.MangkalProperties;
import id.mangkal.geo.GeoPoint;
import id.mangkal.geo.H3Grid;
import java.time.Duration;
import java.time.LocalTime;
import org.springframework.stereotype.Component;

@Component
class VendorRules {

    private static final Duration MIN_WORK = Duration.ofMinutes(60);
    private static final Duration DAY = Duration.ofDays(1);

    private final VendorRepository vendors;
    private final H3Grid grid;
    private final MangkalProperties properties;

    VendorRules(VendorRepository vendors, H3Grid grid, MangkalProperties properties) {
        this.vendors = vendors;
        this.grid = grid;
        this.properties = properties;
    }

    long requireServiceCell(GeoPoint home) {
        long cell = grid.cellOf(home);
        boolean isInside = vendors.hasServiceCells()
                ? vendors.isInServiceArea(cell)
                : properties.serviceArea().contains(home.lat(), home.lng());
        if (!isInside) {
            throw new ApiException(ErrorCode.OUTSIDE_SERVICE_AREA);
        }
        return cell;
    }

    long cellOf(GeoPoint point) {
        return grid.cellOf(point);
    }

    static void requireWorkWindow(LocalTime start, LocalTime end) {
        Duration length = Duration.between(start, end);
        if (length.isNegative() || length.isZero()) {
            length = length.plus(DAY);
        }
        if (length.compareTo(MIN_WORK) < 0) {
            throw ApiException.invalid("workEnd", "Jam kerja minimal 60 menit");
        }
    }
}
