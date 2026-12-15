package features.latencymeasurement.questions.answers;

import java.util.Arrays;

/**
 * Q2: Why the average lies: percentiles by hand.
 *
 * The MEAN mixes everything together. A service where 99% of requests take 10 us and 1% take 5 ms has a
 * mean of ~60 us: a number that NO request actually took. It hides how slow the slow requests are, and
 * still makes the typical one look 6 times worse than it is.
 *
 * PERCENTILES: sort the samples. pN is the value that N% of samples are at or below.
 *   p50 (median)   the typical experience
 *   p99            1 in 100 is slower than this
 *   p99.9          1 in 1,000
 *   max            the worst one: often a GC pause or the OS descheduling the thread
 * Latency distributions are never bell curves: they have a long TAIL. Always report several percentiles
 * and the max, never just the mean (and never mean +- standard deviation, which assumes a bell curve).
 *
 * Why p99 matters: one user action usually makes MANY requests (a web page loads dozens of resources; an
 * order goes through several services). With 100 requests per action, 1 - 0.99^100 = 63% of actions hit
 * at least one p99-slow request. The "rare" tail becomes the common experience.
 *
 * Sorting every sample works for a test. In production, record into an HdrHistogram instead (fixed
 * memory, no allocation, mergeable across threads: see libraries/hdrhistogram).
 *
 * Remember:
 * - Report p50, p99, p99.9 and max, not the mean.
 * - Latency has a long tail. The max is usually a pause (GC, OS, page faults...), and it's real.
 * - With many requests per user action, the p99 becomes what most users see.
 */
public final class Q2 {

    static long counter;

    /** Usually well under 1 us of work; one call in 50 (2%) does ~300 us. */
    static void operation(int i) {
        int loops = (i % 50 == 0) ? 1_000_000 : 1_000;
        for (int j = 0; j < loops; j++) {
            counter += j ^ i;
        }
    }

    static long percentile(long[] sorted, double percent) {
        int index = (int) Math.ceil(percent / 100.0 * sorted.length) - 1;
        return sorted[Math.max(0, index)];
    }

    public static void main(String[] args) {
        int n = 100_000;
        for (int i = 0; i < 20_000; i++) {
            operation(i + 1);                                   // warm up first (Q3)
        }
        long[] samples = new long[n];
        for (int i = 0; i < n; i++) {
            long start = System.nanoTime();
            operation(i + 1);
            samples[i] = System.nanoTime() - start;
        }
        double mean = Arrays.stream(samples).average().orElse(0);
        Arrays.sort(samples);
        System.out.printf("mean   %,10.1f us   <- no request actually took this long%n", mean / 1_000);
        for (double p : new double[] {50, 90, 99, 99.9}) {
            System.out.printf("p%-5s %,10.1f us%n", p == (long) p ? String.valueOf((long) p) : String.valueOf(p), percentile(samples, p) / 1_000.0);
        }
        System.out.printf("max    %,10.1f us%n", samples[n - 1] / 1_000.0);
        System.out.printf("chance that a page making 100 requests sees at least one p99-slow one: %.0f%%%n", (1 - Math.pow(0.99, 100)) * 100);
        // mean          6.3 us   <- no request actually took this long
        // p50           0.3 us
        // p90           0.4 us
        // p99         291.6 us   (the slow 2% start before p99)
        // p99.9       344.0 us
        // max       1,313.8 us   (probably the OS or the GC, not the code)
        // chance that a page making 100 requests sees at least one p99-slow one: 63%
    }
}
