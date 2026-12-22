package features.jvm.examples;

import java.io.IOException;
import java.util.List;

/**
 * GC logging: -Xlog:gc prints a line for each collection. In production, write it to rotating files (the cost
 * is tiny):
 *   -Xlog:gc*:file=gc.log:time,uptime,level,tags:filecount=5,filesize=20m
 *   -XX:+HeapDumpOnOutOfMemoryError -XX:HeapDumpPath=/var/dumps
 *
 * Reading a line:
 *   [0.045s][info][gc] GC(3) Pause Young (Normal) (G1 Evacuation Pause) 14M->3M(32M) 1.120ms
 *    uptime            number  what was collected   why                 before->after(heap size)  pause length
 *
 * Watch the number AFTER each collection. If it keeps rising, you may have a leak.
 */
public final class GcLoggingExample {

    static final class Busy {
        public static void main(String[] args) {
            long total = 0;
            for (int i = 0; i < 100_000; i++) {
                total += new StringBuilder("garbage ".repeat(100)).append(i).length();  // thrown away at once
            }
            System.out.println("built " + total + " characters");
        }
    }

    public static void main(String[] args) throws IOException, InterruptedException {
        List<String> log = ChildJvmExample.run(List.of("-Xmx24m", "-XX:+UseSerialGC", "-Xlog:gc"), Busy.class);
        log.stream().limit(4).forEach(System.out::println);
        System.out.println("GC lines: " + (log.stream().filter(l -> l.contains("Pause")).count() > 0)); // GC lines: true
    }
}
