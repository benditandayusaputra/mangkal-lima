package id.mangkal.geo;

import com.uber.h3core.H3Core;
import com.uber.h3core.util.LatLng;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

@Component
public class H3Grid {

    public static final int RESOLUTION = 9;

    private final H3Core h3;

    H3Grid() {
        try {
            this.h3 = H3Core.newInstance();
        } catch (IOException exception) {
            throw new UncheckedIOException("H3 native library could not be loaded", exception);
        }
    }

    public long cellOf(GeoPoint point) {
        return h3.latLngToCell(point.lat(), point.lng(), RESOLUTION);
    }

    public String toHex(long cell) {
        return h3.h3ToString(cell);
    }

    public long fromHex(String hex) {
        return h3.stringToH3(hex);
    }

    public boolean isValid(String hex) {
        return h3.isValidCell(hex);
    }

    public GeoPoint centerOf(long cell) {
        LatLng center = h3.cellToLatLng(cell);
        return new GeoPoint(center.lat, center.lng);
    }

    public List<Long> disk(long cell, int rings) {
        return List.copyOf(h3.gridDisk(cell, rings));
    }

    public List<Long> neighbors(long cell) {
        return disk(cell, 1).stream().filter(other -> other != cell).toList();
    }

    public String boundaryWkt(long cell) {
        List<LatLng> ring = h3.cellToBoundary(cell);
        String points =
                ring.stream().map(vertex -> vertex.lng + " " + vertex.lat).collect(Collectors.joining(", "));
        LatLng first = ring.get(0);
        return "POLYGON((" + points + ", " + first.lng + " " + first.lat + "))";
    }
}
