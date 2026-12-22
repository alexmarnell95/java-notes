package algorithms.lrucache.examples;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;

/**
 * Making an LRU cache thread-safe. Even get() needs the lock, because it MOVES the entry to the front: it changes the linked
 * list. For the same reason a ReadWriteLock doesn't help: there are no pure reads.
 *
 * One lock around everything is correct and simple, but threads queue for it. In production use Caffeine: it records reads in
 * buffers and updates the order later, so reads rarely wait.
 */
public final class ThreadSafeCacheExample {

    static final class SafeCache<K, V> {
        private final LruCacheExample.LruCache<K, V> cache;     // not thread-safe, and never handed out

        SafeCache(int capacity) {
            cache = new LruCacheExample.LruCache<>(capacity);
        }

        synchronized V get(K key) {
            return cache.get(key);
        }

        synchronized void put(K key, V value) {
            cache.put(key, value);
        }

        /** Two calls that must not be split need ONE lock around both. (synchronized is reentrant, so this is fine.) */
        synchronized V getOrLoad(K key, Function<K, V> loader) {
            V value = get(key);
            if (value == null) {
                value = loader.apply(key);
                put(key, value);
            }
            return value;
        }
    }

    public static void main(String[] args) throws InterruptedException {
        SafeCache<Integer, String> cache = new SafeCache<>(100);
        AtomicInteger loads = new AtomicInteger();
        AtomicInteger wrong = new AtomicInteger();
        AtomicInteger errors = new AtomicInteger();
        List<Thread> threads = new ArrayList<>();
        for (int t = 0; t < 6; t++) {
            Thread thread = new Thread(() -> {
                try {
                    for (int i = 0; i < 20_000; i++) {
                        int key = ThreadLocalRandom.current().nextInt(80);  // 80 keys, so they all fit
                        String value = cache.getOrLoad(key, k -> {
                            loads.incrementAndGet();
                            return "v" + k;
                        });
                        if (!value.equals("v" + key)) {
                            wrong.incrementAndGet();
                        }
                    }
                } catch (RuntimeException e) {                   // an exception would only kill its own thread, so count them
                    errors.incrementAndGet();
                }
            });
            thread.start();
            threads.add(thread);
        }
        for (Thread thread : threads) {
            thread.join();
        }
        System.out.println("loads " + loads + ", wrong " + wrong + ", errors " + errors); // loads 80, wrong 0, errors 0
    }
}
