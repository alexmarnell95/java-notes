package features.latencymeasurement.questions.answers;

import java.util.ArrayList;
import java.util.List;
import org.HdrHistogram.Histogram;

/**
 * Q4: A hiccup meter: measuring the platform's own stalls.
 *
 * A HICCUP METER (the idea behind Azul's jHiccup) measures the PLATFORM, not your code: a thread does
 * almost nothing except expect to run every millisecond, and records how LATE it actually ran. Anything
 * that stops it (a GC pause, a safepoint, the OS running something else on its core, the machine
 * swapping, power-saving states) shows up as lateness. Your application's threads experience at LEAST
 * these stalls too, so this is the floor for your latency.
 *
 * It spins until each deadline (rather than sleeping) so that the OS timer's resolution doesn't swamp
 * the result (15.6 ms on Windows by default). In production you'd run it next to the app for days, and
 * compare its histogram with your app's.
 *
 * Here: first on a quiet JVM, then while another thread churns garbage, keeping a few hundred MB of
 * objects alive so the young collections have lots to copy. With G1 (the default), the pauses stop ALL
 * Java threads, including the meter, for milliseconds at a time.
 *
 * Remember:
 * - Measure the platform first: if a do-nothing thread sees 5 ms stalls, your app will too.
 * - GC pauses stop every Java thread (stop-the-world). They're often the biggest stalls in a JVM.
 * - Other sources: OS scheduling, other processes, power management, page faults, safepoints.
 */
public final class Q4 {

    static Histogram measure(long seconds, Runnable background) throws InterruptedException {
        Thread noise = null;
        if (background != null) {
            noise = new Thread(background);
            noise.setDaemon(true);
            noise.start();
            Thread.sleep(500);
        }
        Histogram lateness = new Histogram(60_000_000_000L, 3);
        long interval = 1_000_000;                                // expect to run every 1 ms
        long next = System.nanoTime() + interval;
        long end = System.nanoTime() + seconds * 1_000_000_000L;
        while (next < end) {
            long now;
            while ((now = System.nanoTime()) < next) {
                Thread.onSpinWait();
            }
            lateness.recordValue(now - next);                     // how late did we get here?
            next += interval;
            if (now > next) {                                     // stalled past the next deadline(s): record each
                while (next < now) {
                    lateness.recordValue(now - next);             // (avoids coordinated omission)
                    next += interval;
                }
            }
        }
        if (noise != null) {
            noise.interrupt();
        }
        return lateness;
    }

    static void print(String label, Histogram h) {
        System.out.printf("%-24s p50 %7.1f us   p99 %8.1f us   p99.9 %8.1f us   max %8.1f us%n", label,
                h.getValueAtPercentile(50) / 1e3, h.getValueAtPercentile(99) / 1e3,
                h.getValueAtPercentile(99.9) / 1e3, h.getMaxValue() / 1e3);
    }

    /** Keeps ~300 MB of small objects alive and keeps replacing them: lots for each young GC to copy. */
    static void churnGarbage() {
        int size = 3_000_000;
        List<long[]> live = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            live.add(new long[10]);
        }
        java.util.Random random = new java.util.Random(1);
        while (!Thread.currentThread().isInterrupted()) {
            live.set(random.nextInt(size), new long[10]);
        }
    }

    public static void main(String[] args) throws InterruptedException {
        print("quiet JVM:", measure(3, null));
        print("with garbage churn:", measure(5, Q4::churnGarbage));
        // quiet JVM:               p50   0.0 us   p99       0.0 us   p99.9     70 us   max    174 us   (OS scheduling)
        // with garbage churn:      p50   0.0 us   p99 205,128 us     p99.9 250,085 us   max 254,149 us   (GC pauses)
        // (0.0 = under nanoTime's 100 ns step on Windows. With churn, a few 250 ms GC pauses fill the tail.)
    }
}
