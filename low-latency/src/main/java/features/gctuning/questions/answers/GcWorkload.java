package features.gctuning.questions.answers;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import org.HdrHistogram.Histogram;

/**
 * Shared by Q4 and Q5: a hiccup meter (see latencymeasurement Q4) and two workloads, run in a child JVM.
 * Prints one line: "RESULT p99=... p99.9=... max=..." in microseconds.
 */
public final class GcWorkload {

    private GcWorkload() {
    }

    /** Keeps ~300 MB of small objects alive and keeps replacing them: lots for the GC to copy and track. */
    static void churn() {
        int size = 3_000_000;
        List<long[]> live = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            live.add(new long[10]);
        }
        Random random = new Random(1);
        while (!Thread.currentThread().isInterrupted()) {
            live.set(random.nextInt(size), new long[10]);
        }
    }

    /** The same ~300 MB live set and random updates, but overwriting in place: no new objects. */
    static void garbageFree() {
        int size = 3_000_000;
        List<long[]> live = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            live.add(new long[10]);
        }
        Random random = new Random(1);
        while (!Thread.currentThread().isInterrupted()) {
            long[] slot = live.get(random.nextInt(size));
            for (int j = 0; j < slot.length; j++) {
                slot[j] = j;                                 // the same writes, into an existing array
            }
        }
    }

    /** Expects to run every 1 ms; records how late it ran (spinning, so the OS timer doesn't matter). */
    static Histogram hiccups(long seconds) {
        Histogram lateness = new Histogram(60_000_000_000L, 3);
        long interval = 1_000_000;
        long next = System.nanoTime() + interval;
        long end = System.nanoTime() + seconds * 1_000_000_000L;
        while (next < end) {
            long now;
            while ((now = System.nanoTime()) < next) {
                Thread.onSpinWait();
            }
            lateness.recordValue(now - next);
            next += interval;
            while (next < now) {                             // stalled past later deadlines: record those too
                lateness.recordValue(now - next);
                next += interval;
            }
        }
        return lateness;
    }

    public static void main(String[] args) throws InterruptedException {
        if (args.length == 0) {
            System.out.println("GcWorkload is a helper: Q4 and Q5 run it in child JVMs with \"churn\" or \"garbageFree\".");
            return;
        }
        Thread worker = new Thread(args[0].equals("churn") ? GcWorkload::churn : GcWorkload::garbageFree);
        worker.setDaemon(true);
        worker.start();
        Thread.sleep(2_000);                                 // let it build the live set first
        Histogram h = hiccups(5);
        System.out.printf("RESULT p99=%.0f p99.9=%.0f max=%.0f%n", h.getValueAtPercentile(99) / 1e3,
                h.getValueAtPercentile(99.9) / 1e3, h.getMaxValue() / 1e3);
    }

    /** Runs the workload in a child JVM with the flags, and returns its RESULT line formatted for printing. */
    static String run(String workload, List<String> flags) {
        List<String> output = support.Jvm.runAndCapture(GcWorkload.class, flags, workload);
        return output.stream().filter(line -> line.startsWith("RESULT")).findFirst()
                .map(line -> {
                    String[] parts = line.substring(7).split(" ");
                    return String.format("p99 %,8d us   p99.9 %,8d us   max %,8d us", Long.parseLong(parts[0].substring(4)),
                            Long.parseLong(parts[1].substring(6)), Long.parseLong(parts[2].substring(4)));
                })
                .orElse("failed: " + (output.isEmpty() ? "no output" : output.get(output.size() - 1)));
    }
}
