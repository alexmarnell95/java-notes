package features.latencymeasurement.examples;

import java.util.Arrays;

/**
 * Percentiles from raw samples: sort, then index. (In production, use an HdrHistogram.)
 */
public final class PercentilesExample {

    static long percentile(long[] sorted, double percent) {
        int index = (int) Math.ceil(percent / 100.0 * sorted.length) - 1;
        return sorted[Math.max(0, index)];
    }

    public static void main(String[] args) {
        long[] latenciesMicros = {12, 15, 11, 13, 900, 14, 12, 16, 11, 13};
        long[] sorted = latenciesMicros.clone();
        Arrays.sort(sorted);
        System.out.println("mean " + Arrays.stream(sorted).average().orElse(0));   // mean 100.7 (misleading!)
        System.out.println("p50  " + percentile(sorted, 50));                    // p50  13
        System.out.println("p90  " + percentile(sorted, 90));                    // p90  16
        System.out.println("max  " + sorted[sorted.length - 1]);                 // max  900
    }
}
