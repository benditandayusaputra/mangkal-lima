package id.mangkal.geo;

import java.util.List;
import org.springframework.stereotype.Service;

@Service
class EstimatedTravelTimeService implements TravelTimeService {

    @Override
    public TravelMatrix matrix(GeoPoint home, List<GeoPoint> stops, TravelProfile profile) {
        int[] fromHome =
                stops.stream().mapToInt(stop -> slots(home, stop, profile)).toArray();
        int[][] between = stops.stream()
                .map(from ->
                        stops.stream().mapToInt(to -> slots(from, to, profile)).toArray())
                .toArray(int[][]::new);
        return new TravelMatrix(fromHome, between);
    }

    private static int slots(GeoPoint from, GeoPoint to, TravelProfile profile) {
        double minutes = Distances.meters(from, to) * profile.roadFactor() / profile.speedMetersPerMinute();
        return (int) Math.ceil(minutes / profile.slotMinutes());
    }
}
