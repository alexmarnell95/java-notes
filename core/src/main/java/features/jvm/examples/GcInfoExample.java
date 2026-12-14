package features.jvm.examples;

import java.lang.management.GarbageCollectorMXBean;
import java.lang.management.ManagementFactory;

/**
 * Which garbage collectors are running, and how often they've collected.
 */
public final class GcInfoExample {

    public static void main(String[] args) {
        for (int i = 0; i < 100; i++) {
            byte[] junk = new byte[500_000];   // make some garbage
            junk[0] = 1;
        }
        for (GarbageCollectorMXBean gc : ManagementFactory.getGarbageCollectorMXBeans()) {
            System.out.println(gc.getName() + ": " + gc.getCollectionCount() + " collections, " + gc.getCollectionTime() + " ms");
        }
    }
}
