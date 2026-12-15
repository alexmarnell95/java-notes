package features.gctuning.questions.answers;

import java.lang.management.GarbageCollectorMXBean;
import java.lang.management.ManagementFactory;
import java.util.List;
import support.Jvm;

/**
 * Q1: The collectors, and choosing one.
 *
 * Java 21's collectors (all GENERATIONAL except where noted: young objects are collected separately,
 * because most objects die young):
 *   Serial      -XX:+UseSerialGC     One thread, stop-the-world. Tiny heaps, containers with one CPU.
 *   Parallel    -XX:+UseParallelGC   Many threads, stop-the-world. Best THROUGHPUT (batch jobs), but long
 *                                    pauses with a big heap: the old generation is compacted all at once.
 *   G1          -XX:+UseG1GC         The DEFAULT (on any machine with 2+ CPUs and 1.8+ GB). Splits the heap
 *                                    into regions, does most old-generation work concurrently, and aims
 *                                    for a pause-time goal (-XX:MaxGCPauseMillis, default 200 ms). Young
 *                                    pauses are typically a few ms to tens of ms.
 *   ZGC         -XX:+UseZGC          Almost everything concurrent, including moving objects. Pauses
 *               -XX:+ZGenerational   under 1 ms whatever the heap size (even terabytes). Generational
 *                                    mode is new in 21 (opt-in; the default from Java 23): use it.
 *   Shenandoah  -XX:+UseShenandoahGC Similar goals to ZGC (concurrent compaction, tiny pauses). In OpenJDK
 *                                    builds such as Temurin, not in Oracle's JDK. Not generational in 21.
 *   Epsilon     -XX:+UseEpsilonGC    Never collects (garbagefree Q5): testing only, or jobs that finish
 *                                    before the heap fills.
 *
 * Choosing for low latency: start with G1, measure. If pauses are too long and you can't reduce the
 * garbage, try Generational ZGC. The low-pause collectors cost some throughput and CPU, and need heap
 * headroom (Q4). In all cases: less garbage beats any tuning (Q5).
 *
 * Remember:
 * - G1 is the default and a good general choice. Parallel = throughput. ZGC/Shenandoah = sub-ms pauses.
 * - On Java 21 use ZGC with -XX:+ZGenerational.
 * - -Xlog:gc shows which collector is in use ("Using G1").
 */
public final class Q1 {

    public static void main(String[] args) {
        if (args.length > 0) {                                   // child: name the collector's parts
            for (GarbageCollectorMXBean gc : ManagementFactory.getGarbageCollectorMXBeans()) {
                System.out.println("BEAN " + gc.getName());
            }
            return;
        }
        List<List<String>> options = List.of(List.of(), List.of("-XX:+UseSerialGC"), List.of("-XX:+UseParallelGC"),
                List.of("-XX:+UseZGC", "-XX:+ZGenerational"), List.of("-XX:+UseShenandoahGC"));
        for (List<String> flags : options) {
            List<String> withLog = new java.util.ArrayList<>(flags);
            withLog.add("-Xlog:gc");
            List<String> output = Jvm.runAndCapture(Q1.class, withLog, "child");
            String using = output.stream().filter(line -> line.contains("Using")).findFirst().orElse("?");
            String beans = String.join(", ", output.stream().filter(line -> line.startsWith("BEAN"))
                    .map(line -> line.substring(5)).toList());
            System.out.printf("%-35s %-30s (%s)%n", flags.isEmpty() ? "(no flags)" : String.join(" ", flags),
                    using.substring(using.indexOf("Using")), beans);
        }
        // (no flags)                          Using G1                       (G1 Young Generation, G1 Old Generation, G1 Concurrent GC)
        // -XX:+UseSerialGC                    Using Serial                   (Copy, MarkSweepCompact)
        // -XX:+UseParallelGC                  Using Parallel                 (PS MarkSweep, PS Scavenge)
        // -XX:+UseZGC -XX:+ZGenerational      Using The Z Garbage Collector  (ZGC Minor Cycles, ZGC Minor Pauses, ...)
        // -XX:+UseShenandoahGC                Using Shenandoah               (Shenandoah Pauses, Shenandoah Cycles)
    }
}
