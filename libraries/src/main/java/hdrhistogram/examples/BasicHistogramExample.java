package hdrhistogram.examples;

import org.HdrHistogram.Histogram;

/**
 * Record values, read percentiles. On Windows, System.nanoTime() ticks every 100 ns, so very fast
 * operations often read as 0 ns.
 */
public final class BasicHistogramExample {

    public static void main(String[] args) {
        Histogram latencies = new Histogram(60_000_000_000L, 3);   // up to 60 s in ns, 3 significant digits

        for (int i = 0; i < 1_000; i++) {
            long start = System.nanoTime();
            Math.sqrt(i);                                           // the thing being timed
            latencies.recordValue(System.nanoTime() - start);
        }

        System.out.printf("p50 %d ns, p99 %d ns, p99.9 %d ns, max %d ns%n",
                latencies.getValueAtPercentile(50), latencies.getValueAtPercentile(99),
                latencies.getValueAtPercentile(99.9), latencies.getMaxValue());
    }
}
