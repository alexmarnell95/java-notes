package algorithms.lrucache.examples;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Random;
import java.util.function.BiConsumer;
import java.util.function.Function;

/**
 * LRU: when the cache is full, throw out the entry that was used LONGEST AGO. Reading counts as using.
 *
 * With room for 2, using X Y X Z:  X -> [X],  Y -> [Y X],  X -> [X Y],  Z -> [Z X]: Y is evicted.
 *
 * A cache is only useful if it's quick, so get and put must be O(1): a hash map finds the entry, and a doubly linked list
 * keeps the order. The map alone doesn't know the order, and the list alone would need an O(n) search.
 *
 * Other policies: FIFO (oldest added goes first), LFU (least often used), TTL (expires after a time), random.
 *
 * This adds what a real cache needs: hit statistics and a listener that's told about evictions.
 */
public final class CachePolicyExample {

    static final class CountingCache<K, V> {
        private final Map<K, V> entries;
        private long hits;
        private long misses;

        CountingCache(int capacity, BiConsumer<K, V> onEvict) {
            entries = new LinkedHashMap<>(16, 0.75f, true) {     // true: access order
                private static final long serialVersionUID = 1L;

                @Override
                protected boolean removeEldestEntry(Map.Entry<K, V> eldest) {
                    boolean evict = size() > capacity;
                    if (evict && onEvict != null) {
                        onEvict.accept(eldest.getKey(), eldest.getValue());
                    }
                    return evict;
                }
            };
        }

        /** Get it, or load it and remember it. */
        V get(K key, Function<K, V> loader) {
            V value = entries.get(key);
            if (value != null) {
                hits++;
                return value;
            }
            misses++;
            value = loader.apply(key);
            entries.put(key, value);
            return value;
        }

        double hitRate() {
            long total = hits + misses;
            return total == 0 ? 0 : (double) hits / total;       // cast first, or it's whole-number division
        }
    }

    public static void main(String[] args) {
        CountingCache<String, Integer> cache = new CountingCache<>(2, (k, _) -> System.out.print("[evict " + k + "] "));
        for (String key : "X Y X Z X Y".split(" ")) {
            cache.get(key, String::length);
            System.out.println(key + " -> " + cache.entries.keySet());   // least recent first
        }
        // X -> [X]
        // Y -> [X, Y]
        // X -> [Y, X]
        // [evict Y] Z -> [X, Z]
        // X -> [Z, X]
        // [evict Z] Y -> [X, Y]
        System.out.printf("%.2f%n", cache.hitRate());            // 0.33: 2 of 6

        // Real traffic is uneven: a few keys get most of the requests, so a small cache still helps a lot
        CountingCache<Integer, String> popular = new CountingCache<>(50, null);
        Random random = new Random(7);                           // a fixed seed gives the same numbers every run
        for (int i = 0; i < 5_000; i++) {
            int page = (int) (Math.pow(random.nextDouble(), 4) * 1_000);  // small numbers are far more likely
            popular.get(page, p -> "page " + p);
        }
        System.out.println("5% of the pages cached, hit rate over 30%: " + (popular.hitRate() > 0.3)); // 5% of the pages cached, hit rate over 30%: true
    }
}
