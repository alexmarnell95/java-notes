package features.garbagefree.questions.answers;

import java.util.List;
import support.Jvm;

/**
 * Q5: Proving it: counting GCs.
 *
 * The most convincing check that code is garbage-free: run it for a while, and see that the GC NEVER
 * RUNS. -Xlog:gc prints one line per collection. Here each loop runs for 3 seconds in a child JVM with
 * a 64 MB heap: the allocating loop (Q2's style, new objects per message) collects many times; the
 * garbage-free one, not once after start-up.
 *
 * Other ways to check:
 * - Jvm.allocatedBytes() (ThreadMXBean.getThreadAllocatedBytes) around the hot path, as in Q1-Q4. Cheap
 *   enough to run in tests and even in production for a few calls.
 * - JMH with -prof gc: gc.alloc.rate.norm = bytes per operation (libraries/jmh Q5). Put it in a test
 *   that fails if a hot path starts allocating.
 * - Java Flight Recorder (-XX:StartFlightRecording) or async-profiler in allocation mode: shows WHERE
 *   allocations come from.
 * - Epsilon GC (-XX:+UnlockExperimentalVMOptions -XX:+UseEpsilonGC): a "collector" that never collects.
 *   The JVM dies with OutOfMemoryError once the heap is used up, a blunt but very clear test.
 *
 * Remember:
 * - "Garbage-free" means no GC logs during a long run (-Xlog:gc).
 * - Guard it with tests: allocated bytes per call, or JMH's gc.alloc.rate.norm.
 * - Find the source of allocations with JFR or async-profiler.
 */
public final class Q5 {

    static long checksum;

    static void allocating() {
        long end = System.nanoTime() + 3_000_000_000L;
        long i = 0;
        while (System.nanoTime() < end) {
            Q2.allocatingHandler(i++);
        }
    }

    static void garbageFree() {
        long end = System.nanoTime() + 3_000_000_000L;
        long i = 0;
        while (System.nanoTime() < end) {
            Q2.reusingHandler(i++);
        }
    }

    public static void main(String[] args) {
        if (args.length > 0) {
            if (args[0].equals("allocating")) {
                allocating();
            } else {
                garbageFree();
            }
            System.out.println("child finished");
            return;
        }
        List<String> flags = List.of("-Xmx64m", "-Xms64m", "-Xlog:gc");
        for (String mode : new String[] {"allocating", "garbageFree"}) {
            List<String> output = Jvm.runAndCapture(Q5.class, flags, mode);
            List<String> gcs = output.stream().filter(line -> line.contains("Pause")).toList();
            System.out.printf("%-12s %,6d GC pauses in 3 seconds%n", mode + ":", gcs.size());
            gcs.stream().limit(2).forEach(line -> System.out.println("    " + line));
        }
        // allocating:     121 GC pauses in 3 seconds
        //     [0.078s][info][gc] GC(0) Pause Young (Normal) (G1 Evacuation Pause) 21M->0M(64M) 1.392ms
        //     [0.111s][info][gc] GC(1) Pause Young (Normal) (G1 Evacuation Pause) 35M->0M(64M) 1.190ms
        // garbageFree:      0 GC pauses in 3 seconds
    }
}
