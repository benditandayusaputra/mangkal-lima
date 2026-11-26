package id.mangkal.evaluation;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.stream.IntStream;

final class RankMetrics {

    static final int TOP = 3;

    private RankMetrics() {}

    static boolean isTopHit(List<Integer> labelRanks, double[] scores) {
        int bestLabel = labelRanks.stream().mapToInt(Integer::intValue).max().orElse(Integer.MIN_VALUE);
        return IntStream.range(0, scores.length)
                .boxed()
                .sorted(Comparator.comparingDouble((Integer index) -> scores[index])
                        .reversed())
                .limit(TOP)
                .anyMatch(index -> labelRanks.get(index) == bestLabel);
    }

    static double spearman(double[] first, double[] second) {
        if (first.length < 2) {
            return 0;
        }
        double[] rankFirst = ranks(first);
        double[] rankSecond = ranks(second);
        double meanFirst = Arrays.stream(rankFirst).average().orElse(0);
        double meanSecond = Arrays.stream(rankSecond).average().orElse(0);
        double covariance = 0;
        double varianceFirst = 0;
        double varianceSecond = 0;
        for (int index = 0; index < first.length; index++) {
            double left = rankFirst[index] - meanFirst;
            double right = rankSecond[index] - meanSecond;
            covariance += left * right;
            varianceFirst += left * left;
            varianceSecond += right * right;
        }
        double denominator = Math.sqrt(varianceFirst * varianceSecond);
        return denominator == 0 ? 0 : covariance / denominator;
    }

    static double[] ranks(double[] values) {
        Integer[] order = IntStream.range(0, values.length).boxed().toArray(Integer[]::new);
        Arrays.sort(order, Comparator.comparingDouble(index -> values[index]));
        double[] ranks = new double[values.length];
        int start = 0;
        while (start < order.length) {
            int end = start;
            while (end + 1 < order.length && values[order[end + 1]] == values[order[start]]) {
                end++;
            }
            double average = (start + end) / 2.0 + 1;
            for (int index = start; index <= end; index++) {
                ranks[order[index]] = average;
            }
            start = end + 1;
        }
        return ranks;
    }
}
