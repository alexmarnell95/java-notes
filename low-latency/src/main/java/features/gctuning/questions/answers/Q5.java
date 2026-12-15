package features.gctuning.questions.answers;

import java.util.List;

/**
 * Q5: Putting it together: the best GC tuning is less garbage.
 *
 * Same live set (~300 MB), same random updates, same collector (G1): one workload allocates a new array
 * for each update, the other writes into the existing array. The garbage-free one gives the collector
 * nothing to do, so the hiccup meter sees no GC pauses at all, with the DEFAULT collector and no tuning.
 *
 * A checklist for a low-latency service's GC:
 * 1. Make the hot path garbage-free (garbagefree). Then most of the rest barely matters.
 * 2. Fixed heap: -Xms = -Xmx, with headroom (2-4 x the live data). -XX:+AlwaysPreTouch.
 * 3. Collector: G1 by default. If its pauses are still too long, Generational ZGC (-XX:+UseZGC
 *    -XX:+ZGenerational on Java 21).
 * 4. Log GC and safepoints to rotating files, always: -Xlog:gc*,safepoint:file=...
 * 5. Measure with a hiccup meter (or your own latency histograms) under realistic load, for hours.
 * 6. Watch for: Pause Full, Allocation Stall (ZGC), "to-space exhausted" (G1), and the after-GC heap
 *    growing over time.
 * 7. Avoid: System.gc() in the code (or use -XX:+DisableExplicitGC), finalizers, huge object graphs that
 *    churn, and very large heaps with a stop-the-world collector.
 *
 * Remember:
 * - No garbage = no GC work = no GC pauses, whatever the collector.
 * - Then: fixed, pre-touched heap; G1 or ZGC; GC logs always on; measure.
 */
public final class Q5 {

    public static void main(String[] args) {
        List<String> flags = List.of("-Xms2g", "-Xmx2g", "-XX:+UseG1GC");
        System.out.println("G1, allocating workload:   " + GcWorkload.run("churn", flags));
        System.out.println("G1, garbage-free workload: " + GcWorkload.run("garbageFree", flags));
        // G1, allocating workload:   p99  139,461 us   p99.9  184,549 us   max  189,530 us
        // G1, garbage-free workload: p99        1 us   p99.9       41 us   max      380 us   (OS noise only: no GC ran)
        // 500 times better at the max, with no GC tuning at all
    }
}
