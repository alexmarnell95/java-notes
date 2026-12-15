package algorithms.primitivemap.questions.answers;

import algorithms.primitivemap.examples.LongLongHashMap;
import java.util.HashMap;
import java.util.Map;
import support.Jvm;

/**
 * Q4: Boxing on lookup: what HashMap<Long, ...>.get costs.
 *
 * map.get(id) with a long id: the method takes an Object, so the compiler inserts Long.valueOf(id).
 * Long caches only -128..127, so every lookup with a bigger key creates a NEW Long, just to compare it
 * with keys that already exist. A Long is 24 bytes (12-byte header + 8-byte value, rounded up to a
 * multiple of 8). A million lookups per second = 24 MB/s of garbage from READING a map. (Same for containsKey, remove, and put, which also boxes the value.)
 *
 * ESCAPE ANALYSIS (jit Q4) can remove that Long if HashMap.get, hashCode() and equals() are all
 * inlined into the caller, so the JIT can see the Long never escapes. Sometimes it does, sometimes not:
 * it depends on inlining decisions, which depend on code size and how many key types the call sites
 * have seen (jit Q3). Here the boxed lookups are made through a method that ALSO sees String keys, so
 * the calls aren't inlined, which is common in real code.
 *
 * A primitive map takes the long directly: nothing to box, nothing to allocate, whatever the JIT decides.
 *
 * Remember:
 * - HashMap<Long, V>.get(long) boxes the key on every call (above 127).
 * - Escape analysis MAY remove it, but don't rely on it in a hot path.
 * - Primitive-keyed maps (Agrona, fastutil, Eclipse Collections, your own) never box.
 */
public final class Q4 {

    static long lookups(Map<Object, Long> map, long[] ids) {
        long sum = 0;
        for (long id : ids) {
            Long value = map.get(id);                              // Long.valueOf(id): boxing
            if (value != null) {
                sum += value;
            }
        }
        return sum;
    }

    public static void main(String[] args) {
        int n = 100_000;
        Map<Object, Long> boxed = new HashMap<>();
        LongLongHashMap primitive = new LongLongHashMap(n, -1);
        long[] ids = new long[1_000_000];
        for (int i = 0; i < n; i++) {
            boxed.put(1_000_000L + i, (long) i);
            primitive.put(1_000_000L + i, i);
        }
        for (int i = 0; i < ids.length; i++) {
            ids[i] = 1_000_000L + i % n;
        }
        Map<Object, Long> other = new HashMap<>(Map.of("a", 1L, "b", 2L));
        long sink = 0;
        for (int round = 0; round < 5; round++) {                       // warm up; the call site sees two map key types
            sink += lookups(boxed, ids) + lookups(other, new long[] {1, 2});
            for (long id : ids) {
                sink += primitive.get(id);
            }
        }

        long before = Jvm.allocatedBytes();
        sink += lookups(boxed, ids);
        long boxedBytes = Jvm.allocatedBytes() - before;

        before = Jvm.allocatedBytes();
        for (long id : ids) {
            sink += primitive.get(id);
        }
        long primitiveBytes = Jvm.allocatedBytes() - before;

        System.out.printf("HashMap<Long, Long>.get x 1,000,000: %,11d bytes allocated (%.0f bytes per lookup)%n", boxedBytes, boxedBytes / 1e6);
        System.out.printf("LongLongHashMap.get x 1,000,000:     %,11d bytes allocated%s%n", primitiveBytes, sink == 0 ? "!" : "");
        // HashMap<Long, Long>.get x 1,000,000:  24,000,000 bytes allocated (24 bytes per lookup: one Long each)
        // LongLongHashMap.get x 1,000,000:               0 bytes allocated
    }
}
