package features.latencymeasurement.questions.answers;

import org.HdrHistogram.Histogram;

/**
 * Q5: Putting it together: timestamps along a pipeline.
 *
 * Record a nanoTime() at each STAGE BOUNDARY for every message: t0 received, t1 decoded, t2 processed,
 * t3 encoded. Each stage's latency is a DIFFERENCE between two timestamps, and so is the total (t3 - t0).
 * Afterwards (or periodically, from another thread), feed the differences into one histogram per stage.
 *
 * Why raw timestamps instead of a timer around each stage:
 * - Each stage boundary costs ONE nanoTime call (~20 ns), not two. Stages add up EXACTLY to the total,
 *   with no gaps between timers.
 * - The timestamps can travel WITH the message, even across threads and queues (the Disruptor, Aeron and
 *   SBE messages often carry them), so you can measure the queueing time between stages too.
 * - Recording into PRE-ALLOCATED long[] arrays allocates nothing in the hot path (garbagefree).
 *   Histograms are also allocation-free once created.
 *
 * The per-stage view tells you WHERE the time goes. Here "process" has an occasional slow path, and the
 * per-stage percentiles show it's responsible for the end-to-end tail, which the total alone can't say.
 *
 * Remember:
 * - Timestamp the boundaries, subtract afterwards. Stages then add up to the total.
 * - Pre-allocate the timestamp storage, so measuring doesn't allocate or cause GC.
 * - Per-stage percentiles show which stage owns the tail.
 */
public final class Q5 {

    static final int MESSAGES = 200_000;
    static final int STAGES = 4;                                  // received, decoded, processed, encoded

    static long sink;

    static void work(int loops) {
        for (int i = 0; i < loops; i++) {
            sink += i * 31L;
        }
    }

    public static void main(String[] args) {
        long[] timestamps = new long[MESSAGES * STAGES];          // allocated ONCE, before the run
        for (int round = 0; round < 2; round++) {                 // round 0 warms up, round 1 is measured
            for (int m = 0; m < MESSAGES; m++) {
                int base = m * STAGES;
                timestamps[base] = System.nanoTime();             // t0: received
                work(200);                                        //     decode
                timestamps[base + 1] = System.nanoTime();         // t1: decoded
                work(m % 500 == 0 ? 200_000 : 300);               //     process (occasionally slow)
                timestamps[base + 2] = System.nanoTime();         // t2: processed
                work(100);                                        //     encode
                timestamps[base + 3] = System.nanoTime();         // t3: encoded
            }
        }

        String[] names = {"decode", "process", "encode"};
        Histogram[] stages = new Histogram[3];
        Histogram total = new Histogram(3);
        for (int s = 0; s < 3; s++) {
            stages[s] = new Histogram(3);
        }
        for (int m = 0; m < MESSAGES; m++) {
            int base = m * STAGES;
            for (int s = 0; s < 3; s++) {
                stages[s].recordValue(timestamps[base + s + 1] - timestamps[base + s]);
            }
            total.recordValue(timestamps[base + 3] - timestamps[base]);
        }
        System.out.printf("%-12s %10s %10s %10s %10s%n", "stage", "p50 us", "p99 us", "p99.9 us", "max us");
        for (int s = 0; s < 3; s++) {
            printRow(names[s], stages[s]);
        }
        printRow("end to end", total);
        // stage            p50 us     p99 us   p99.9 us     max us
        // decode              0.1        0.1        0.1       18.1
        // process             0.1        0.2       54.7      194.8   <- the tail comes from here
        // encode              0.0        0.1        0.1       49.3
        // end to end          0.2        0.3       54.8      194.8
    }

    static void printRow(String name, Histogram h) {
        System.out.printf("%-12s %10.1f %10.1f %10.1f %10.1f%n", name, h.getValueAtPercentile(50) / 1e3,
                h.getValueAtPercentile(99) / 1e3, h.getValueAtPercentile(99.9) / 1e3, h.getMaxValue() / 1e3);
    }
}
