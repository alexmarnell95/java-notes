package features.jvm.questions.answers;

import java.lang.management.GarbageCollectorMXBean;
import java.lang.management.ManagementFactory;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Q7: Choosing a garbage collector.
 *
 *   SERIAL      one GC thread, stop-the-world. Tiny heaps, single-CPU containers, small tools.
 *   PARALLEL    many GC threads, stop-the-world. Best THROUGHPUT, so batch jobs that don't mind pauses.
 *   G1          the DEFAULT. Region-based, with a pause-time target (-XX:MaxGCPauseMillis, default 200ms).
 *               A good balance for most services.
 *   ZGC         concurrent, sub-millisecond pauses whatever the heap size (MBs to TBs). Generational
 *               since Java 21. For LATENCY-sensitive services. Costs some throughput and CPU.
 *   SHENANDOAH  concurrent, low-pause, similar goals to ZGC (from Red Hat; in most OpenJDK builds).
 *   EPSILON     does no GC at all: allocation until the heap runs out. For tests and garbage-free
 *               low-latency experiments.
 *
 * Remember:
 * - Start with the default (G1). Change only when MEASUREMENTS show GC pauses or throughput are a problem.
 * - Latency-critical: ZGC (-XX:+UseZGC). Throughput-critical batch: Parallel (-XX:+UseParallelGC).
 * - The fastest GC is the one that never runs. Allocating less beats tuning (low-latency/garbagefree).
 */
public final class Q7 {

    public static final class Report {
        public static void main(String[] args) {
            List<String> names = ManagementFactory.getGarbageCollectorMXBeans().stream()
                    .map(GarbageCollectorMXBean::getName)
                    .collect(Collectors.toList());
            System.out.println(names);
        }
    }

    public static void main(String[] args) {
        for (String flag : List.of("-XX:+UseSerialGC", "-XX:+UseParallelGC", "-XX:+UseG1GC", "-XX:+UseZGC")) {
            Q4.runJava(List.of("-Xmx64m", flag), Report.class)
                    .forEach(line -> System.out.printf("%-20s %s%n", flag, line));
        }
        System.out.print("this JVM (default)   ");
        Report.main(args);
    }
}
