package hdrhistogram.questions.answers;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicBoolean;
import org.HdrHistogram.Histogram;
import org.HdrHistogram.Recorder;

/**
 * Q4: Recording from many threads with Recorder.
 *
 * Histogram is NOT thread-safe: recordValue() does an unsynchronised counts[i]++, so concurrent writers
 * lose counts (see concurrency). ConcurrentHistogram and SynchronizedHistogram are safe, but reading one
 * while it's being written gives inconsistent results.
 *
 * Recorder is the tool for "workers record, a reporter reads every interval":
 * - recordValue() is safe from any number of threads, WAIT-FREE (never blocks), and doesn't allocate.
 * - getIntervalHistogram() atomically swaps in a fresh histogram, and returns everything recorded SINCE
 *   THE LAST CALL. That's a stable, consistent snapshot the reporter can read at leisure.
 * - Pass the previous interval histogram back in (getIntervalHistogram(recycled)) to reuse it, so the
 *   reporter allocates nothing either.
 * - histogram.add(other) combines intervals into a running total.
 *
 * Remember:
 * - Many writers + periodic reporting -> Recorder. One thread -> plain Histogram.
 * - Interval histograms show how latency CHANGES over time (a spike every 30 s = a GC or a timer).
 *   Keep a total as well.
 */
public final class Q4 {

    public static void main(String[] args) throws InterruptedException {
        Recorder recorder = new Recorder(3);
        AtomicBoolean running = new AtomicBoolean(true);

        List<Thread> workers = new ArrayList<>();
        for (int w = 0; w < 3; w++) {
            workers.add(Thread.ofPlatform().name("worker-" + w).start(() -> {
                ThreadLocalRandom random = ThreadLocalRandom.current();
                while (running.get()) {
                    recorder.recordValue(10 + random.nextInt(90));        // pretend: 10-100 µs
                    Thread.onSpinWait();
                }
            }));
        }

        Histogram total = new Histogram(3);
        Histogram interval = null;
        for (int i = 1; i <= 5; i++) {
            Thread.sleep(200);
            interval = recorder.getIntervalHistogram(interval);          // swap, reusing the old one
            total.add(interval);
            System.out.printf("interval %d: %,10d values  p50 %3d us  p99 %3d us%n",
                    i, interval.getTotalCount(), interval.getValueAtPercentile(50), interval.getValueAtPercentile(99));
        }
        running.set(false);
        for (Thread worker : workers) {
            worker.join();
        }
        System.out.printf("total:      %,10d values  p50 %3d us  p99 %3d us  max %3d us%n",
                total.getTotalCount(), total.getValueAtPercentile(50), total.getValueAtPercentile(99), total.getMaxValue());
        // p50 54 us, p99 99 us in every interval. Counts depend on the machine (about 2 million per interval here).
    }
}
