package algorithms.lrucache.questions.answers;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Q5: Making it thread-safe.
 *
 * Q3's cache has two shared structures, a HashMap and a linked list, that must change TOGETHER. With
 * several threads, their pointer updates interleave: nodes get lost or linked twice, the map and the
 * list disagree, the size goes past the capacity, or a NullPointerException appears.
 *
 * Even get needs the lock: in an LRU cache, get WRITES. It moves the node to the front of the list.
 * A ReadWriteLock doesn't help for the same reason. Every operation is a write.
 *
 * Simple fix: make every method synchronized (one lock). Correct, but only one thread at a time uses
 * the cache, so it's a bottleneck under heavy load.
 * Production: use Caffeine (Caffeine.newBuilder().maximumSize(10_000).build()). It's concurrent,
 * near-LRU (W-TinyLFU), and records the reads in buffers that are replayed in batches, so reads hardly
 * ever block.
 *
 * Remember:
 * - Several structures that must stay consistent with each other = one lock around all of them (or a
 *   very careful lock-free design).
 * - In an LRU cache, a "read" is a write. Plan for it.
 * - Don't write your own concurrent cache for production. Use Caffeine.
 */
public final class Q5 {

    static final class SynchronizedLruCache<K, V> {
        private final Q3.LruCache<K, V> cache;

        SynchronizedLruCache(int capacity) {
            cache = new Q3.LruCache<>(capacity);
        }

        synchronized V get(K key) {
            return cache.get(key);
        }

        synchronized void put(K key, V value) {
            cache.put(key, value);
        }

        synchronized int size() {
            return cache.size();
        }
    }

    interface Cache {
        Object get(int key);

        void put(int key, Object value);

        int size();
    }

    static String hammer(Cache cache) {
        AtomicInteger errors = new AtomicInteger();
        try (ExecutorService pool = Executors.newFixedThreadPool(8)) {
            for (int t = 0; t < 8; t++) {
                pool.submit(() -> {
                    for (int i = 0; i < 100_000; i++) {
                        int key = ThreadLocalRandom.current().nextInt(200);
                        try {
                            if (cache.get(key) == null) {
                                cache.put(key, key);
                            }
                        } catch (RuntimeException e) {
                            errors.incrementAndGet();
                        }
                    }
                });
            }
        }
        return "size " + cache.size() + " (capacity 50), exceptions " + errors.get();
    }

    public static void main(String[] args) {
        Q3.LruCache<Integer, Object> unsafe = new Q3.LruCache<>(50);
        System.out.println("unsafe:       " + hammer(new Cache() {
            public Object get(int key) {
                return unsafe.get(key);
            }

            public void put(int key, Object value) {
                unsafe.put(key, value);
            }

            public int size() {
                return unsafe.size();
            }
        }));

        SynchronizedLruCache<Integer, Object> safe = new SynchronizedLruCache<>(50);
        System.out.println("synchronized: " + hammer(new Cache() {
            public Object get(int key) {
                return safe.get(key);
            }

            public void put(int key, Object value) {
                safe.put(key, value);
            }

            public int size() {
                return safe.size();
            }
        }));
    }
}
