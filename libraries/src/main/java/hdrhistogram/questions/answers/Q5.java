package hdrhistogram.questions.answers;

import java.util.function.IntUnaryOperator;
import org.HdrHistogram.Histogram;

/**
 * Q5: Putting it together: a latency test harness.
 *
 * LatencyHarness.run(name, operation, ratePerSecond, warmupSeconds, testSeconds):
 * 1. WARM-UP: run at the target rate, then reset() the histogram so JIT compilation isn't measured (JMH Q1).
 * 2. FIXED RATE: request i is DUE at start + i x interval. Busy-wait until then (sleeping is far too
 *    imprecise at microsecond scale).
 * 3. Latency = end - INTENDED time (Q3), so stalls and backlog are counted honestly.
 * 4. Report the percentiles (Q1).
 *
 * The operation takes 2 µs, so the system can handle at most 500,000 per second:
 *   10% load   latency ~ the service time. Requests almost never wait for each other.
 *   80% load   still fine at p50, but the tail grows. Any hiccup creates a queue that takes a while
 *              to drain.
 *   120% load  OVER CAPACITY: the queue grows without limit, and so does latency (to hundreds of ms
 *              here). Throughput can't rise above capacity, so latency explodes instead.
 * This is basic QUEUEING THEORY: latency rises sharply as utilisation approaches 100%. That's why
 * low-latency systems run well below capacity.
 *
 * Measuring from the intended time is honest but unforgiving. Any OS or GC pause of the test thread
 * (a few ms is common on a desktop) creates a backlog, which shows up in p99.9 and max. Run tests
 * several times, on a quiet machine.
 *
 * Remember:
 * - Warm up, then reset(). Fixed rate. Measure from the intended time. Report the percentiles.
 * - Test at the expected rate AND at higher rates. Know where your system's latency "knee" is.
 * - System.nanoTime() costs ~20-30 ns (and only ticks every 100 ns on Windows). Use JMH for operations
 *   much shorter than a microsecond.
 */
public final class Q5 {

    static final class LatencyHarness {
        private final Histogram histogram = new Histogram(10_000_000_000L, 3);   // up to 10 s in ns
        private long sink;

        void run(String name, IntUnaryOperator operation, int ratePerSecond, double warmupSeconds, double testSeconds) {
            drive(operation, ratePerSecond, warmupSeconds);
            histogram.reset();                                          // forget the warm-up
            drive(operation, ratePerSecond, testSeconds);
            System.out.printf("%-10s %,9d ops  p50 %,8.1f us  p99 %,10.1f us  p99.9 %,10.1f us  max %,10.1f us%n",
                    name, histogram.getTotalCount(), histogram.getValueAtPercentile(50) / 1_000.0,
                    histogram.getValueAtPercentile(99) / 1_000.0, histogram.getValueAtPercentile(99.9) / 1_000.0,
                    histogram.getMaxValue() / 1_000.0);
        }

        private void drive(IntUnaryOperator operation, int ratePerSecond, double seconds) {
            long interval = 1_000_000_000L / ratePerSecond;
            long count = (long) (seconds * ratePerSecond);
            long start = System.nanoTime();
            for (long i = 0; i < count; i++) {
                long intended = start + i * interval;
                while (System.nanoTime() < intended) {
                    Thread.onSpinWait();                                // busy-wait until it's due
                }
                sink += operation.applyAsInt((int) i);
                histogram.recordValue(System.nanoTime() - intended);   // from the INTENDED time
            }
        }
    }

    /** Stands in for real work that takes 2 µs. */
    static int twoMicrosOfWork(int i) {
        long end = System.nanoTime() + 2_000;
        while (System.nanoTime() < end) {
            Thread.onSpinWait();
        }
        return i & 1;
    }

    public static void main(String[] args) {
        LatencyHarness harness = new LatencyHarness();
        harness.run("10% load", Q5::twoMicrosOfWork, 50_000, 0.2, 0.5);
        harness.run("80% load", Q5::twoMicrosOfWork, 400_000, 0.2, 0.5);
        harness.run("120% load", Q5::twoMicrosOfWork, 600_000, 0.2, 0.5);
        System.out.println("(sink " + harness.sink + ")");
        // 10% load    p50 2 us   p99 ~ 6 us
        // 80% load    p50 2 us   p99 ~ 70-100 us: over 10x worse in the tail
        // 120% load   p50 ~ 70,000 us+, p99 ~ 140,000 us+: the queue just keeps growing
        // (one test run hit a ~5 ms OS hiccup even at 10% load, so run it more than once)
    }
}
