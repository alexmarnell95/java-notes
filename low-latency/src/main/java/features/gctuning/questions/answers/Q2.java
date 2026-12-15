package features.gctuning.questions.answers;

import java.util.ArrayList;
import java.util.List;
import support.Jvm;

/**
 * Q2: Reading a GC log.
 *
 * -Xlog:gc (unified logging, Java 9+) prints one line per collection:
 *   [0.245s][info][gc] GC(3) Pause Young (Normal) (G1 Evacuation Pause) 51M->13M(256M) 2.345ms
 *    uptime            gc#   what kind of pause   why it happened         heap before->after(heap size) pause
 * - Pause Young: only the young generation was collected (the common, short pause).
 * - (Normal) / (Concurrent Start) / (Prepare Mixed) / Pause Young (Mixed): G1's cycle. A concurrent mark
 *   starts when the old generation is ~45% full, then MIXED collections clean old regions too.
 * - Pause Full: the whole heap, stop-the-world, slow. In a low-latency service, a Full GC is an incident:
 *   the heap is too small, or something is leaking.
 * - "51M->13M": 51 MB in use before, 13 MB after. The "after" number creeping up over time = live data
 *   growing (a leak, or a cache that never evicts).
 *
 * More detail: -Xlog:gc* (every GC subsystem: phases, per-generation sizes, CPU time), -Xlog:gc+phases=debug.
 * -Xlog:safepoint shows ALL stop-the-world pauses, not only GC ones (deoptimisation, biased-lock revocation
 * in old JDKs, thread dumps, class redefinition...). The time to REACH a safepoint is part of every pause.
 *
 * In production: always log GC, to a rotating file, not stdout:
 *   -Xlog:gc*,safepoint:file=gc.log:time,uptime,level,tags:filecount=10,filesize=50m
 * It costs almost nothing, and without it you can't explain a latency spike after the fact.
 *
 * Remember:
 * - Each line: pause type, cause, heap before->after(size), pause time.
 * - Pause Full in a latency-sensitive service = something is wrong.
 * - Always run production with GC logging to rotating files (and include safepoints).
 */
public final class Q2 {

    static Object keep;

    public static void main(String[] args) {
        if (args.length > 0) {
            List<byte[]> retained = new ArrayList<>();
            for (int i = 0; i < 400_000; i++) {
                keep = new byte[1_024];                          // mostly short-lived garbage...
                if (i % 20 == 0) {
                    retained.add(new byte[1_024]);              // ...and some that lives on (20 MB in all)
                }
            }
            System.out.println("child retained " + retained.size() + " arrays");
            return;
        }
        List<String> output = Jvm.runAndCapture(Q2.class, List.of("-Xmx128m", "-Xlog:gc"), "child");
        output.stream().filter(line -> line.contains("Pause")).limit(6).forEach(System.out::println);
        long pauses = output.stream().filter(line -> line.contains("Pause")).count();
        System.out.println("... " + pauses + " pauses in total");
        // [0.051s][info][gc] GC(0) Pause Young (Normal) (G1 Evacuation Pause) 21M->1M(128M) 1.489ms
        // [0.061s][info][gc] GC(1) Pause Young (Normal) (G1 Evacuation Pause) 35M->3M(128M) 1.452ms
        // [0.082s][info][gc] GC(2) Pause Young (Normal) (G1 Evacuation Pause) 75M->7M(128M) 2.455ms
        // ...   the "after" number grows (1M, 3M, 7M, 10M, 13M, 17M) as the retained arrays accumulate
        // ... 7 pauses in total
    }
}
