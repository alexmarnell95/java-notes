package features.jvm.questions.answers;

import java.util.ArrayList;
import java.util.List;

/**
 * Q8: GC logging.
 *
 * A typical unified-logging line (Java 9+):
 *   [0.123s][info][gc] GC(3) Pause Young (Normal) (G1 Evacuation Pause) 24M->3M(64M) 1.234ms
 *    uptime   level tag  GC id  what happened    why it happened         heap before->after(total)  pause time
 *
 * Remember:
 * - -Xlog:gc for a one-line summary per collection. -Xlog:gc* for full details (phases, heap regions).
 * - Production: -Xlog:gc*:file=gc.log:time,uptime,level,tags:filecount=5,filesize=20m
 *   (rotated files, with wall-clock timestamps so they line up with application logs).
 * - GC logging is cheap. Turn it on in production BEFORE you need it.
 * - Look for: frequent Full GCs, pause times above your SLA, heap-after-GC climbing steadily (a leak, Q9),
 *   and "to-space exhausted" (G1 running out of free regions).
 */
public final class Q8 {

    public static final class Allocate {
        public static void main(String[] args) {
            List<byte[]> keep = new ArrayList<>();
            for (int i = 0; i < 300; i++) {
                byte[] chunk = new byte[200_000];
                if (i % 10 == 0) {
                    keep.add(chunk);         // keep a few alive, so some objects survive
                }
            }
            System.out.println("kept " + keep.size() + " chunks");
        }
    }

    public static void main(String[] args) {
        Q4.runJava(List.of("-Xmx32m", "-XX:+UseG1GC", "-Xlog:gc"), Allocate.class)
                .forEach(line -> System.out.println("[child] " + line));
    }
}
