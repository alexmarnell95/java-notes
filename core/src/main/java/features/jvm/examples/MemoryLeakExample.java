package features.jvm.examples;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * A memory leak in Java: objects you've finished with, but that can still be REACHED, so the GC must keep them.
 *
 * Common causes:
 * - a static collection or cache that only ever grows (below)
 * - listeners and callbacks that are never removed
 * - ThreadLocal values left behind in pooled threads
 * - inner classes that keep their outer object (keywords/InnerClassLeakExample)
 * - streams, connections and other resources that are never closed
 *
 * Finding one: check that used heap AFTER a GC keeps climbing, take a heap dump
 * (jcmd <pid> GC.heap_dump file.hprof), open it in Eclipse MAT or VisualVM, and look at which objects keep the
 * biggest groups alive.
 */
public final class MemoryLeakExample {

    static final Map<Integer, byte[]> THUMBNAILS = new HashMap<>();          // never cleared: a leak

    static final Map<Integer, byte[]> BOUNDED = new LinkedHashMap<>() {      // the fix: a size limit
        private static final long serialVersionUID = 1L;

        @Override
        protected boolean removeEldestEntry(Map.Entry<Integer, byte[]> eldest) {
            return size() > 20;
        }
    };

    static long usedMb() {
        System.gc();                                     // measure only what can't be collected
        Runtime rt = Runtime.getRuntime();
        return (rt.totalMemory() - rt.freeMemory()) / (1024 * 1024);
    }

    static long growth(Map<Integer, byte[]> cache) {
        long before = usedMb();
        for (int i = 0; i < 300; i++) {
            cache.put(i, new byte[200_000]);             // 60 MB in total
        }
        return usedMb() - before;
    }

    public static void main(String[] args) {
        System.out.println("bounded grew by under 20 MB: " + (growth(BOUNDED) < 20)); // bounded grew by under 20 MB: true
        System.out.println("leaky grew by over 40 MB: " + (growth(THUMBNAILS) > 40)); // leaky grew by over 40 MB: true
        System.out.println(BOUNDED.size() + " " + THUMBNAILS.size());                 // 20 300
    }
}
