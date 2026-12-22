package features.jvm.examples;

import java.lang.management.GarbageCollectorMXBean;
import java.lang.management.ManagementFactory;

/**
 * How garbage collection works:
 * - An object is alive if it can be REACHED from a GC root: local variables of running threads, static fields,
 *   and a few others. Everything else is garbage, even objects that point at each other in a circle.
 * - GENERATIONAL HYPOTHESIS: most objects die young. So new ones go in a small young generation, which is
 *   collected often and cheaply. Survivors are promoted to the old generation.
 * - MINOR collection: just the young generation, short. MAJOR/FULL: the old one or everything, longer.
 * - STOP-THE-WORLD: a pause where all application threads wait for the collector.
 *
 * Choosing a collector:
 *   Serial      -XX:+UseSerialGC      one thread, least memory: small heaps and small containers
 *   Parallel    -XX:+UseParallelGC    most work done overall, but longer pauses: batch jobs
 *   G1          -XX:+UseG1GC          balances the two: the usual default
 *   ZGC         -XX:+UseZGC           pauses under a millisecond, even with huge heaps; uses more CPU and memory
 *   Shenandoah  -XX:+UseShenandoahGC  similar aims to ZGC. Not in every JDK build
 */
public final class GcInfoExample {

    static void showCollectors() {
        for (GarbageCollectorMXBean gc : ManagementFactory.getGarbageCollectorMXBeans()) {
            System.out.println("  " + gc.getName() + ": " + gc.getCollectionCount() + " collections, "
                    + gc.getCollectionTime() + " ms");
        }
    }

    public static void main(String[] args) {
        System.out.println("before:");
        showCollectors();                          // the names tell you which GC is in use, e.g. "G1 Young Generation"
        long total = 0;
        for (int i = 0; i < 2_000; i++) {
            byte[] junk = new byte[1_000_000];     // unreachable as soon as the next loop starts
            total += junk.length;
        }
        System.out.println("after allocating " + total / 1_000_000 + " MB:"); // after allocating 2000 MB:
        showCollectors();                          // more collections, but little time: dead objects cost almost nothing
    }
}
