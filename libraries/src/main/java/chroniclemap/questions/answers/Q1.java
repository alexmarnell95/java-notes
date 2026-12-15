package chroniclemap.questions.answers;

import java.util.Map;
import net.openhft.chronicle.map.ChronicleMap;
import support.JvmFlags;

/**
 * Q1: What Chronicle Map is, and sizing it.
 *
 * Chronicle Map is a key-value map stored OFF-HEAP (outside the Java heap, in memory-mapped memory),
 * optionally PERSISTED to a file, and shareable between PROCESSES on the same machine. It implements
 * ConcurrentMap, so the API is familiar: put, get, remove, merge, compute...
 *
 * vs ConcurrentHashMap:
 * - Keys and values are SERIALISED into bytes. get() DESERIALISES a NEW copy each time, so changing that
 *   copy does NOT change the map. You must put() it back. (A HashMap returns the object itself.)
 * - Millions of entries don't add work for the garbage collector (Q3), and the data can survive restarts (Q2).
 * - It must be SIZED UP FRONT: the memory is laid out when it's created. entries(n) is the expected
 *   number of entries. averageKey/averageValue (or averageKeySize/averageValueSize) give typical sizes,
 *   for variable-length types such as String. Fixed-size types (Long, Integer...) need no average.
 *   Going well past the configured size makes it slower, and eventually throws.
 *
 * Remember:
 * - ChronicleMap.of(K.class, V.class).name(...).entries(n).averageKey(k).averageValue(v).create().
 * - get() returns a COPY. Modify, then put() it back.
 * - Close it when finished (it holds off-heap memory). It's a Closeable, so use try-with-resources.
 */
public final class Q1 {

    public static void main(String[] args) {
        if (JvmFlags.relaunchWith(JvmFlags.CHRONICLE, Q1.class, args)) {
            return;
        }

        try (ChronicleMap<String, String> users = ChronicleMap.of(String.class, String.class)
                .name("users")
                .entries(10_000)
                .averageKey("user-00001")
                .averageValue("Alice Smith")
                .create()) {

            users.put("user-00001", "Alice Smith");
            users.put("user-00002", "Bob Jones");
            System.out.println(users.get("user-00001") + ", size " + users.size());   // Alice Smith, size 2

            Map<String, String> asMap = users;                                         // it's a normal Map too
            asMap.putIfAbsent("user-00002", "someone else");
            System.out.println(asMap.get("user-00002"));                               // Bob Jones
            System.out.printf("off-heap memory reserved: %,d bytes%n", users.offHeapMemoryUsed());
        }

        try (ChronicleMap<String, StringBuilder> notes = ChronicleMap.of(String.class, StringBuilder.class)
                .name("notes").entries(100).averageKey("k1").averageValue(new StringBuilder("a short note")).create()) {
            notes.put("k1", new StringBuilder("hello"));
            StringBuilder copy = notes.get("k1");
            copy.append(" world");                                                     // changes the COPY only
            System.out.println("after changing the copy: " + notes.get("k1"));         // hello
            notes.put("k1", copy);
            System.out.println("after putting it back:   " + notes.get("k1"));         // hello world
        }
    }
}
