package algorithms.lrucache.questions.answers;

import java.util.Random;
import java.util.function.BiConsumer;

/**
 * Q4: Hit and miss stats and an eviction listener.
 *
 * Wrap Q3's cache and count hits and misses in get. Q3's put returns the evicted value, and the
 * listener also needs its key. So, before each put, remember the least recently used node: if the put
 * evicts anything, that's the one. (In a real cache, the listener would be called inside the eviction code.)
 *
 * Simulation: real traffic is SKEWED, with a few keys requested far more often than others. With a
 * cache much smaller than the key space, LRU still gets a high hit rate, because the popular keys stay
 * near the front.
 *
 * Remember:
 * - Always measure a cache's HIT RATE. A cache with a low hit rate only adds overhead and memory.
 * - Eviction listeners are useful for metrics, writing dirty entries back, or closing resources held by
 *   values. Keep them quick, because they run inside put.
 */
public final class Q4 {

    static final class InstrumentedCache<K, V> {
        private final Q3.LruCache<K, V> cache;
        private final BiConsumer<K, V> onEvict;
        private long hits;
        private long misses;

        InstrumentedCache(int capacity, BiConsumer<K, V> onEvict) {
            this.cache = new Q3.LruCache<>(capacity);
            this.onEvict = onEvict;
        }

        V get(K key) {
            V value = cache.get(key);
            if (value == null) {
                misses++;
            } else {
                hits++;
            }
            return value;
        }

        void put(K key, V value) {
            Q3.LruCache.Node<K, V> leastRecent = cache.leastRecent();   // the victim, if this put evicts
            V evicted = cache.put(key, value);
            if (evicted != null && onEvict != null) {
                onEvict.accept(leastRecent.key, evicted);
            }
        }

        double hitRate() {
            return hits + misses == 0 ? 0 : (double) hits / (hits + misses);
        }

        long hits() {
            return hits;
        }

        long misses() {
            return misses;
        }
    }

    public static void main(String[] args) {
        long[] evictions = {0};
        InstrumentedCache<String, String> small = new InstrumentedCache<>(2,
                (k, v) -> System.out.println("  evicted " + k + "=" + v));
        small.put("a", "1");
        small.put("b", "2");
        small.put("c", "3");                      // evicted a=1

        InstrumentedCache<Integer, String> cache = new InstrumentedCache<>(100, (k, v) -> evictions[0]++);
        Random random = new Random(42);
        for (int i = 0; i < 10_000; i++) {
            int key = (int) Math.min(999, Math.abs(random.nextGaussian()) * 60);   // skewed: small keys are popular
            if (cache.get(key) == null) {
                cache.put(key, "data-" + key);    // "load from the database"
            }
        }
        System.out.printf("1,000 possible keys, cache of 100: hits=%d misses=%d hit rate=%.1f%% evictions=%d%n",
                cache.hits(), cache.misses(), cache.hitRate() * 100, evictions[0]);
    }
}
