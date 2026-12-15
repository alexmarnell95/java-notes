package agrona.questions.answers;

import java.lang.management.ManagementFactory;
import java.util.HashMap;
import java.util.Map;
import org.agrona.collections.Int2IntHashMap;
import org.agrona.collections.IntArrayList;
import org.agrona.collections.Long2ObjectHashMap;
import support.JvmFlags;

/**
 * Q3: Primitive collections: no boxing, no garbage.
 *
 * HashMap<Integer, Integer> stores OBJECTS. Every key and value outside -128..127 is boxed into a new
 * Integer, and every entry is a separate Node object. Int2IntHashMap stores ints directly in one
 * int[] (open addressing: keys and values side by side, no Node objects). Updating it allocates
 * NOTHING, and the data is compact, so it's friendlier to the CPU cache too.
 *
 * MISSING VALUE: get(int) returns an int, so it can't return null. You choose a value that means
 * "absent" when creating the map (here -1), and get() returns it for missing keys. Pick a value that
 * can never be real data. The map REFUSES to store it: put(key, missingValue) throws
 * IllegalArgumentException (Q7 shows why 0 is a bad choice for a position).
 *
 * Others: Int2ObjectHashMap, Long2LongHashMap, Long2ObjectHashMap, Object2IntHashMap, IntHashSet,
 * LongHashSet, IntArrayList, LongArrayList, plus caches and LRU variants.
 *
 * Remember:
 * - Boxing collections allocate on every update with large numbers. Agrona's primitive maps don't.
 * - Use the primitive methods (get(int), put(int, int)). The Map<Integer, Integer> methods still exist
 *   for compatibility, but they box.
 * - Choose the missingValue carefully, and don't iterate with the boxing forEach on the hot path.
 */
public final class Q3 {

    static long allocatedBytes() {
        return ((com.sun.management.ThreadMXBean) ManagementFactory.getThreadMXBean()).getCurrentThreadAllocatedBytes();
    }

    public static void main(String[] args) {
        if (JvmFlags.relaunchWith(JvmFlags.AGRONA, Q3.class, args)) {
            return;
        }

        int events = 1_000_000;
        int ids = 10_000;

        Map<Integer, Integer> boxed = new HashMap<>();
        Int2IntHashMap primitive = new Int2IntHashMap(-1);          // -1 = "missing"
        for (int id = 1_000; id < 1_000 + ids; id++) {               // create every entry up front
            boxed.put(id, 0);
            primitive.put(id, 0);
        }

        long before = allocatedBytes();
        for (int i = 0; i < events; i++) {
            boxed.merge(1_000 + i % ids, 1, Integer::sum);
        }
        long boxedBytes = allocatedBytes() - before;

        before = allocatedBytes();
        for (int i = 0; i < events; i++) {
            int id = 1_000 + i % ids;
            primitive.put(id, primitive.get(id) + 1);
        }
        long primitiveBytes = allocatedBytes() - before;

        System.out.printf("HashMap<Integer, Integer>: %,d bytes allocated for %,d updates%n", boxedBytes, events);
        System.out.printf("Int2IntHashMap:            %,d bytes allocated%n", primitiveBytes);
        System.out.println("same counts? " + (boxed.get(1_234) == primitive.get(1_234)) + ", count for id 1234 = " + primitive.get(1_234));
        System.out.println("missing key returns " + primitive.get(42));
        // HashMap: ~ 16,000,000 bytes (a new 16-byte Integer per update). Int2IntHashMap: ~ 0 (a few hundred
        // bytes of one-off noise from the measurement itself)
        // same counts? true, count for id 1234 = 100
        // missing key returns -1

        Long2ObjectHashMap<String> names = new Long2ObjectHashMap<>();
        names.put(10_000_000_001L, "alice");
        IntArrayList prices = new IntArrayList();
        prices.addInt(101);
        prices.addInt(99);
        System.out.println(names.get(10_000_000_001L) + " " + prices.getInt(1));   // alice 99
    }
}
