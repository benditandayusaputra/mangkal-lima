package id.mangkal.weather;

import id.mangkal.common.MangkalProperties;
import id.mangkal.geo.GeoPoint;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
class WeatherGrid {

    private static final double STEP_DEGREES = 0.05;
    private static final int KEY_SCALE = 2;

    private final MangkalProperties.ServiceArea area;

    WeatherGrid(MangkalProperties properties) {
        this.area = properties.serviceArea();
    }

    String keyOf(GeoPoint point) {
        return snap(point.lat()) + "," + snap(point.lng());
    }

    List<GeoPoint> points() {
        List<GeoPoint> points = new ArrayList<>();
        for (double lat = snap(area.south()); lat <= area.north() + STEP_DEGREES; lat += STEP_DEGREES) {
            for (double lng = snap(area.west()); lng <= area.east() + STEP_DEGREES; lng += STEP_DEGREES) {
                points.add(new GeoPoint(snap(lat), snap(lng)));
            }
        }
        return List.copyOf(points);
    }

    private static double snap(double degrees) {
        double snapped = Math.round(degrees / STEP_DEGREES) * STEP_DEGREES;
        return BigDecimal.valueOf(snapped)
                .setScale(KEY_SCALE, RoundingMode.HALF_UP)
                .doubleValue();
    }
}
