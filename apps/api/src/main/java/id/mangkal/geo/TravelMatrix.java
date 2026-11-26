package id.mangkal.geo;

import java.util.Arrays;

public final class TravelMatrix {

    private final int[] fromHome;
    private final int[][] between;

    public TravelMatrix(int[] fromHome, int[][] between) {
        this.fromHome = fromHome.clone();
        this.between = Arrays.stream(between).map(int[]::clone).toArray(int[][]::new);
    }

    public int[] fromHomeSlots() {
        return fromHome.clone();
    }

    public int[][] betweenSlots() {
        return Arrays.stream(between).map(int[]::clone).toArray(int[][]::new);
    }
}
