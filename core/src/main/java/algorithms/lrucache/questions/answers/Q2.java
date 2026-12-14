package algorithms.lrucache.questions.answers;

import java.io.Serial;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Q2: The quick way: LinkedHashMap.
 *
 * LinkedHashMap is a HashMap that also keeps its entries in a doubly linked list. With
 * accessOrder = true, every get or put moves the entry to the END of that list. removeEldestEntry is
 * called after each put, and returning true removes the FIRST entry: the least recently used.
 * Iteration runs from least to most recently used.
 *
 * Remember:
 * - new LinkedHashMap<>(capacity, 0.75f, true) gives ACCESS order. The default (false) is insertion order.
 * - Override removeEldestEntry to bound the size. That's the whole LRU cache.
 * - It's not thread-safe (Q5).
 */
public final class Q2 {

    static final class LruCache<K, V> extends LinkedHashMap<K, V> {
        @Serial
        private static final long serialVersionUID = 1L;   // LinkedHashMap is Serializable
        private final int capacity;

        LruCache(int capacity) {
            super(16, 0.75f, true);          // true = access order
            this.capacity = capacity;
        }

        @Override
        protected boolean removeEldestEntry(Map.Entry<K, V> eldest) {
            return size() > capacity;
        }
    }

    public static void main(String[] args) {
        LruCache<String, Integer> cache = new LruCache<>(3);
        for (String key : new String[] {"A", "B", "C", "A", "D", "B"}) {
            if (cache.get(key) == null) {
                cache.put(key, key.charAt(0) - 'A');
                System.out.println(key + " miss -> " + cache.keySet() + "  (least recent first)");
            } else {
                System.out.println(key + " hit  -> " + cache.keySet());
            }
        }
        // ... D miss -> [C, A, D] (B evicted), B miss -> [A, D, B] (C evicted)
    }
}
