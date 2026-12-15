package algorithms.primitivemap.questions.answers;

import algorithms.primitivemap.examples.LongLongHashMap;
import java.util.Arrays;

/**
 * Q3: Resizing: the one slow put.
 *
 * When the map passes its load factor (60% here), put() allocates a table twice the size and re-inserts
 * EVERY entry. Most puts take tens of nanoseconds; the put that triggers a resize of a large map takes
 * MILLISECONDS (re-inserting millions of entries, plus allocating and zeroing a big new array, which
 * the GC may then have to deal with). Amortised over all the puts it's cheap, but for latency it's a
 * spike in the middle of the day, exactly when the map is busiest.
 *
 * The fixes:
 * - PRE-SIZE the map for the maximum expected size at start-up (new LongLongHashMap(5_000_000, ...)).
 *   Then it never resizes in the hot path. The cost is memory reserved up front.
 * - If the size really is unknown: incremental resizing (move a few entries per operation, keeping both
 *   tables for a while), or resize at a quiet moment you choose.
 * Same advice for ArrayList, HashMap, StringBuilder... any growable structure on a hot path.
 *
 * Remember:
 * - Resizing re-inserts everything: one put becomes a multi-millisecond spike.
 * - Pre-size hot-path maps (and lists, builders) for their maximum size at start-up.
 * - Amortised O(1) is not the same as O(1) every time.
 */
public final class Q3 {

    static void timePuts(String label, LongLongHashMap map, int count) {
        long[] nanos = new long[count];
        for (int i = 0; i < count; i++) {
            long start = System.nanoTime();
            map.put(i * 31L, i);
            nanos[i] = System.nanoTime() - start;
        }
        long[] sorted = nanos.clone();
        Arrays.sort(sorted);
        System.out.printf("%-28s p50 %,6d ns   p99.99 %,10d ns   max %,11d ns   (capacity now %,d)%n",
                label, sorted[count / 2], sorted[(int) (count * 0.9999)], sorted[count - 1], map.capacity());
        StringBuilder slowest = new StringBuilder();
        for (int i = 0; i < count; i++) {
            if (nanos[i] > 1_000_000) {
                slowest.append(String.format("%,d (%,d us)  ", i + 1, nanos[i] / 1_000));
            }
        }
        if (!slowest.isEmpty()) {
            System.out.println("    puts over 1 ms, at put number: " + slowest);
        }
    }

    public static void main(String[] args) {
        int count = 5_000_000;
        timePuts("warm-up", new LongLongHashMap(16, -1), count);
        timePuts("starting small (16):", new LongLongHashMap(16, -1), count);
        timePuts("pre-sized for 5,000,000:", new LongLongHashMap(count, -1), count);
        // starting small (16):         p50    100 ns   p99.99      2,100 ns   max  74,474,800 ns   (capacity now 8,388,608)
        //     puts over 1 ms, at put number: 78,644 (1,133 us)  157,287 (2,476 us)  314,573 (5,739 us)  629,146 (11,615 us)
        //                                    1,258,292 (25,548 us)  2,516,583 (74,474 us)     <- each one a resize
        // pre-sized for 5,000,000:     p50    100 ns   p99.99      2,100 ns   max     227,300 ns   (no resizes)
    }
}
