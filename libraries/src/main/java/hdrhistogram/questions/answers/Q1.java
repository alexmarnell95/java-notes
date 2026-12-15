package hdrhistogram.questions.answers;

import java.util.Random;
import org.HdrHistogram.Histogram;

/**
 * Q1: Recording latencies and reading percentiles.
 *
 * A HISTOGRAM counts how many values fall into each range (bucket). From the counts you can read any
 * percentile, the mean and the max, without keeping every value.
 * - Keeping every value: memory grows forever, and percentiles need a sort.
 * - Just an average: hides the slow outliers, which are what matter (JMH Q2).
 * - HdrHistogram ("High Dynamic Range"): FIXED memory, recordValue() takes a few nanoseconds and never
 *   allocates, it covers a huge range (nanoseconds to hours), and has a precision you choose (Q2).
 *   It's the standard tool for latency in Java (used by Aeron, Cassandra, wrk2 and others).
 *
 * The simulated latencies below are mostly 20-60 µs, with just under 1% slow (1-5 ms) and 0.05% very slow
 * (20 ms+). The mean (~ 79 µs) describes almost no request. Even p99 (59 µs) looks fine, because the slow
 * requests are just under 1%. Only p99.9 and max show them.
 *
 * Remember:
 * - new Histogram(highestValue, significantDigits), then recordValue(v) and getValueAtPercentile(99.0).
 * - Record in one unit (usually nanoseconds or microseconds) and convert when printing.
 * - Report p50, p99, p99.9, p99.99 and max. Never just the mean, and not even just p99.
 */
public final class Q1 {

    public static void main(String[] args) {
        Histogram histogram = new Histogram(3_600_000_000L, 3);     // up to 1 hour in µs, 3 significant digits
        Random random = new Random(42);

        for (int i = 0; i < 10_000; i++) {
            long micros;
            double roll = random.nextDouble();
            if (roll < 0.0005) {
                micros = 20_000 + random.nextInt(30_000);           // very slow: 20-50 ms
            } else if (roll < 0.01) {
                micros = 1_000 + random.nextInt(4_000);             // slow: 1-5 ms
            } else {
                micros = 20 + random.nextInt(40);                   // normal: 20-60 µs
            }
            histogram.recordValue(micros);
        }

        System.out.println("count  " + histogram.getTotalCount());
        System.out.printf("mean   %.1f us%n", histogram.getMean());
        for (double p : new double[] {50, 90, 99, 99.9}) {
            System.out.printf("p%-5s %,d us%n", p, histogram.getValueAtPercentile(p));
        }
        System.out.printf("max    %,d us%n", histogram.getMaxValue());
        // mean 78.6 us, p50 40 us, p90 56 us, p99 59 us (looks fine!), p99.9 4,827 us, max 47,935 us
    }
}
