package id.mangkal.scoring;

import java.util.Arrays;

public final class Percentiles {

    private static final int MAX_SCORE = 100;

    private Percentiles() {}

    public static int[] rank(double[] values) {
        int[] ranks = new int[values.length];
        if (values.length <= 1) {
            Arrays.fill(ranks, values.length == 1 && values[0] > 0 ? MAX_SCORE : 0);
            return ranks;
        }
        double[] sorted = values.clone();
        Arrays.sort(sorted);
        for (int index = 0; index < values.length; index++) {
            ranks[index] = rankOf(sorted, values[index]);
        }
        return ranks;
    }

    private static int rankOf(double[] sorted, double value) {
        int below = lowerBound(sorted, value);
        double share = (double) below / (sorted.length - 1);
        return (int) Math.round(Math.min(1, share) * MAX_SCORE);
    }

    private static int lowerBound(double[] sorted, double value) {
        int low = 0;
        int high = sorted.length;
        while (low < high) {
            int middle = (low + high) >>> 1;
            if (sorted[middle] < value) {
                low = middle + 1;
            } else {
                high = middle;
            }
        }
        return low;
    }
}
