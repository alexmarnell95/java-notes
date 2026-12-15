package hdrhistogram.examples;

import org.HdrHistogram.Histogram;

/**
 * Record latency from the INTENDED start time of each request, not from when it was actually sent.
 */
public final class CoordinatedOmissionExample {

    public static void main(String[] args) {
        Histogram histogram = new Histogram(3);
        long intervalNanos = 1_000_000;                       // the schedule: one request per ms
        long start = System.nanoTime();

        for (int i = 0; i < 100; i++) {
            long intended = start + i * intervalNanos;
            while (System.nanoTime() < intended) {
                Thread.onSpinWait();
            }
            if (i == 50) {
                busyFor(20_000_000);                          // a 20 ms stall
            }
            histogram.recordValue(System.nanoTime() - intended);   // NOT (now - actual send time)
        }
        System.out.printf("p50 %,d ns, p90 %,d ns, max %,d ns%n",
                histogram.getValueAtPercentile(50), histogram.getValueAtPercentile(90), histogram.getMaxValue());
        // the ~20 requests delayed by the stall all show up as slow, so p90 is in the milliseconds
    }

    static void busyFor(long nanos) {
        long end = System.nanoTime() + nanos;
        while (System.nanoTime() < end) {
            Thread.onSpinWait();
        }
    }
}
