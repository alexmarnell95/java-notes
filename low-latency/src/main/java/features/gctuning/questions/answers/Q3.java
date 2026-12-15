package features.gctuning.questions.answers;

import java.util.List;
import support.Jvm;

/**
 * Q3: Heap sizing: -Xms, -Xmx and AlwaysPreTouch.
 *
 * -Xmx = the maximum heap. -Xms = the starting heap. If they differ, the JVM grows (and shrinks) the heap
 * as it runs, which can trigger extra GCs and resizing work at unpredictable moments. Low-latency
 * services set -Xms EQUAL to -Xmx: the heap is a fixed size from the start.
 *
 * But even then, the OS only gives the JVM real memory pages when each page is FIRST TOUCHED. The first
 * write to every 4 KB page causes a PAGE FAULT (the OS finds and zeroes a physical page): a few
 * microseconds each, and they happen during your first GCs or allocations, i.e. during the trading day.
 * -XX:+AlwaysPreTouch makes the JVM touch every page of the heap at START-UP instead. Start-up is slower
 * (the child below takes noticeably longer to start with a 2 GB pre-touched heap), but no page faults
 * happen later.
 *
 * The demo: allocating a 512 MB array in fresh, untouched memory, vs in memory that was already touched.
 * (With an 8 GB heap, pre-touching takes seconds. Large pages, -XX:+UseLargePages, reduce both the page
 * faults and TLB misses further, but need OS set-up.)
 *
 * Remember:
 * - -Xms = -Xmx: no heap resizing at run time.
 * - -XX:+AlwaysPreTouch: pay the page faults at start-up, not during the day.
 * - Leave headroom: a heap that's nearly full collects constantly. Size it for the live data x 2-4.
 */
public final class Q3 {

    public static void main(String[] args) {
        if (args.length > 0) {
            long start = System.nanoTime();
            byte[] first = new byte[512 * 1024 * 1024];          // fresh pages (unless pre-touched)
            long firstMillis = (System.nanoTime() - start) / 1_000_000;
            first = null;
            System.gc();
            start = System.nanoTime();
            byte[] second = new byte[512 * 1024 * 1024];          // reuses memory that's already been touched
            long secondMillis = (System.nanoTime() - start) / 1_000_000;
            System.out.printf("RESULT first 512 MB array %d ms, second %d ms%s%n", firstMillis, secondMillis,
                    first == null && second.length > 0 ? "" : "!");
            return;
        }
        for (List<String> flags : List.of(List.of("-Xms2g", "-Xmx2g"), List.of("-Xms2g", "-Xmx2g", "-XX:+AlwaysPreTouch"))) {
            long start = System.nanoTime();
            List<String> output = Jvm.runAndCapture(Q3.class, flags, "child");
            long totalMillis = (System.nanoTime() - start) / 1_000_000;
            String result = output.stream().filter(line -> line.startsWith("RESULT")).findFirst().orElse("RESULT ?");
            System.out.printf("%-38s %s  (whole child JVM: %,d ms)%n", String.join(" ", flags), result.substring(7), totalMillis);
        }
        // -Xms2g -Xmx2g                          first 512 MB array 217 ms, second 24 ms  (whole child JVM: 380 ms)
        // -Xms2g -Xmx2g -XX:+AlwaysPreTouch      first 512 MB array 22 ms, second 21 ms   (whole child JVM: 580 ms)
        // Pre-touching moved ~200 ms of page faults from the first allocation to start-up.
    }
}
