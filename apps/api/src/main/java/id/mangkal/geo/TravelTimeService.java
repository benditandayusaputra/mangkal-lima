package id.mangkal.geo;

import java.util.List;

public interface TravelTimeService {

    TravelMatrix matrix(GeoPoint home, List<GeoPoint> stops, TravelProfile profile);
}
