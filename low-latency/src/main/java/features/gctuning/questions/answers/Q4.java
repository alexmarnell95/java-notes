package features.gctuning.questions.answers;

import java.util.List;

/**
 * Q4: Comparing pause times: G1, Parallel, ZGC and Shenandoah.
 *
 * The same workload in each child JVM: a thread keeps ~300 MB of small objects alive and keeps replacing
 * them at random (lots of garbage, AND lots of live data to trace and move), while a hiccup meter
 * (GcWorkload, latencymeasurement Q4) records how late it wakes. The meter does nothing else, so its
 * stalls are the platform's: mostly GC pauses. All runs use a fixed 2 GB heap.
 *
 * Results here (max stall):
 *   Parallel     ~460 ms   everything stops while it copies the live objects
 *   G1           ~190 ms   young pauses copying the many live objects
 *   ZGC (gen.)   ~8 ms     p99 24 us: collection work is concurrent. The worst stalls are most likely
 *                          ALLOCATION STALLS: this workload allocates as fast as it can, so the
 *                          concurrent collector sometimes falls behind (see below)
 *   Shenandoah   ~2 ms     p99 49 us
 *
 * What the low-pause collectors cost:
 * - CPU: concurrent marking and moving runs on other cores, alongside the application.
 * - Throughput: LOAD BARRIERS (a small check on every reference read) slow the application slightly.
 * - Headroom: the application keeps allocating while a cycle runs, so they need spare heap. If allocation
 *   outruns the collector, threads are STALLED ("Allocation Stall" in ZGC's log): a pause by another name.
 *
 * Remember:
 * - Stop-the-world collectors' pauses grow with the live data they must copy. ZGC/Shenandoah's don't.
 * - ZGC (generational on Java 21) gives sub-ms pauses, for some CPU and throughput.
 * - Measure with YOUR workload: a hiccup meter + GC logs, under realistic load.
 */
public final class Q4 {

    public static void main(String[] args) {
        List<String> heap = List.of("-Xms2g", "-Xmx2g");
        String[][] collectors = {
                {"Parallel", "-XX:+UseParallelGC"},
                {"G1", "-XX:+UseG1GC"},
                {"ZGC (generational)", "-XX:+UseZGC", "-XX:+ZGenerational"},
                {"Shenandoah", "-XX:+UseShenandoahGC"}};
        for (String[] collector : collectors) {
            List<String> flags = new java.util.ArrayList<>(heap);
            flags.addAll(List.of(collector).subList(1, collector.length));
            System.out.printf("%-20s %s%n", collector[0] + ":", GcWorkload.run("churn", flags));
        }
        // Parallel:            p99  412,090 us   p99.9  457,179 us   max  462,160 us
        // G1:                  p99  138,150 us   p99.9  183,108 us   max  188,088 us
        // ZGC (generational):  p99       24 us   p99.9    3,011 us   max    8,012 us
        // Shenandoah:          p99       49 us   p99.9      482 us   max    2,263 us
    }
}
