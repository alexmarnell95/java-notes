package chroniclemap.questions.answers;

import java.lang.management.GarbageCollectorMXBean;
import java.lang.management.ManagementFactory;
import java.util.HashMap;
import java.util.Map;
import net.openhft.chronicle.map.ChronicleMap;
import support.JvmFlags;

/**
 * Q3: Off-heap storage: keeping data out of the GC's way.
 *
 * A HashMap<Long, Long> with 1,000,000 entries holds about 3 million objects on the heap (a Node, a
 * key Long and a value Long per entry): about 90 MB here. Every FULL garbage collection must trace all
 * of them, so a big on-heap cache makes GC pauses longer, even if the cache never changes.
 *
 * Chronicle Map keeps the entries OFF-HEAP, as bytes in memory the GC doesn't scan. Filling it adds
 * nothing to the heap, and full GCs take as long as before. The map can even be bigger than the heap
 * (or than RAM, since it can be backed by a file).
 *
 * Measuring traps (both hit while writing this answer):
 * - Measure the heap used by the ENTRIES: take the baseline after creating the map, before filling
 *   it. Chronicle itself loads ~ 18 MB of one-off machinery (classes, generated code) when first used.
 * - Keep the object you're measuring REACHABLE until after the measurement. Otherwise the JIT knows
 *   it's dead, and the GC collects it mid-measurement (that once reported a NEGATIVE size here).
 *
 * The price: every get() deserialises the value. For larger values, use getUsing(key, reusableObject),
 * which reads into an object you supply instead of creating a new one: zero garbage per read.
 *
 * Remember:
 * - Big, long-lived data on the heap = slower full GCs. Off-heap = invisible to the GC.
 * - Off-heap reads deserialise. Use getUsing with a reused object on hot paths.
 * - Off-heap memory isn't limited by -Xmx. Watch it separately (offHeapMemoryUsed()).
 */
public final class Q3 {

    static long usedHeapAfterGc() {
        System.gc();
        Runtime runtime = Runtime.getRuntime();
        return runtime.totalMemory() - runtime.freeMemory();
    }

    static long fullGcMillis() {
        long before = 0;
        for (GarbageCollectorMXBean gc : ManagementFactory.getGarbageCollectorMXBeans()) {
            before += gc.getCollectionTime();
        }
        System.gc();
        long after = 0;
        for (GarbageCollectorMXBean gc : ManagementFactory.getGarbageCollectorMXBeans()) {
            after += gc.getCollectionTime();
        }
        return after - before;
    }

    static void fill(Map<Long, Long> map, int n) {
        for (long i = 0; i < n; i++) {
            map.put(i * 1_000, i);
        }
    }

    public static void main(String[] args) {
        if (JvmFlags.relaunchWith(JvmFlags.CHRONICLE, Q3.class, args)) {
            return;
        }
        int n = 1_000_000;

        Map<Long, Long> heapMap = new HashMap<>();
        long baseline = usedHeapAfterGc();
        long gcEmpty = fullGcMillis();
        fill(heapMap, n);
        long bytes = usedHeapAfterGc() - baseline;
        long gcFull = fullGcMillis();
        System.out.printf("HashMap:      entries use %,11d bytes of heap; full GC %2d ms empty -> %2d ms full (%,d entries)%n",
                bytes, gcEmpty, gcFull, heapMap.size());       // using heapMap here keeps it reachable until now
        heapMap = null;

        try (ChronicleMap<Long, Long> offHeap = ChronicleMap.of(Long.class, Long.class).name("off-heap").entries(n).create()) {
            baseline = usedHeapAfterGc();                      // after creating the map, before filling it
            gcEmpty = fullGcMillis();
            fill(offHeap, n);
            bytes = usedHeapAfterGc() - baseline;
            gcFull = fullGcMillis();
            System.out.printf("ChronicleMap: entries use %,11d bytes of heap; full GC %2d ms empty -> %2d ms full (%,d entries, %,d bytes off-heap)%n",
                    bytes, gcEmpty, gcFull, offHeap.size(), offHeap.offHeapMemoryUsed());

            Long value = offHeap.getUsing(5_000L, 0L);         // reads into the object given (most useful with mutable values)
            System.out.println("getUsing: " + value);          // 5
        }
        // HashMap:      entries use ~ 92,000,000 bytes of heap; full GC ~ 9 ms empty -> ~ 50 ms full
        // ChronicleMap: entries use ~ 40,000 bytes of heap; full GC ~ 16 ms -> ~ 17 ms: unchanged
        //   (its "empty" GC is slower than the HashMap's because Chronicle's own machinery is on the heap)
    }
}
