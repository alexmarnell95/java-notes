package features.gctuning.examples;

import java.lang.management.GarbageCollectorMXBean;
import java.lang.management.ManagementFactory;

/**
 * Which collector is this JVM using, and how often has it run? Try running it with VM options such as
 * -XX:+UseZGC -XX:+ZGenerational, or -XX:+UseParallelGC, and -Xlog:gc.
 */
public final class GcFlagsExample {

    public static void main(String[] args) {
        for (int i = 0; i < 1_000_000; i++) {
            byte[] garbage = new byte[1_000];
            if (garbage.length == 0) {
                System.out.println("never");
            }
        }
        for (GarbageCollectorMXBean gc : ManagementFactory.getGarbageCollectorMXBeans()) {
            System.out.println(gc.getName() + ": " + gc.getCollectionCount() + " collections, " + gc.getCollectionTime() + " ms");
        }
        // G1 Young Generation: N collections, N ms   (and the other parts of the collector)
    }
}
