package algorithms.objectpool.questions.answers;

import java.util.function.Supplier;
import support.Jvm;

/**
 * Q1: A simple single-threaded pool.
 *
 * An OBJECT POOL creates objects once and hands them out again and again:
 *   acquire()   take a free object (no allocation)
 *   release(o)  give it back for the next acquire
 * Free objects are kept in a simple array-based stack (LIFO): the most recently released object is
 * reused first, and it's the one most likely to still be in the CPU cache.
 *
 * When the pool is empty, the options are:
 * - GROW: create a new object (allocation in the hot path, but never fails). Fine as a fallback, if you
 *   log/count it so you can size the pool properly.
 * - FAIL: return null or throw. Forces the caller to handle back-pressure (drop, retry, reject). Common
 *   in low-latency systems, where a fixed pool is part of the capacity plan.
 * - WAIT: block until something is released (connection pools do this). Rarely right on a hot path.
 * This version grows, and counts how often it had to.
 *
 * Remember:
 * - Pool = pre-create, then acquire/release instead of new. No allocation after start-up.
 * - LIFO reuse keeps recently used (cache-warm) objects in play.
 * - Decide what "empty" means: grow (and count it), fail, or wait.
 */
public final class Q1 {

    static final class Pool<T> {
        private final Object[] free;
        private final Supplier<T> factory;
        private int size;
        int grown;

        Pool(int capacity, Supplier<T> factory) {
            this.free = new Object[capacity];
            this.factory = factory;
            for (int i = 0; i < capacity; i++) {
                free[size++] = factory.get();
            }
        }

        @SuppressWarnings("unchecked")
        T acquire() {
            if (size == 0) {
                grown++;
                return factory.get();                     // empty: grow (and count it)
            }
            T object = (T) free[--size];
            free[size] = null;
            return object;
        }

        void release(T object) {
            if (size < free.length) {
                free[size++] = object;                    // if the pool is full, just drop it for the GC
            }
        }
    }

    static final class Order {
        long id;
        long price;
    }

    public static void main(String[] args) {
        Pool<Order> pool = new Pool<>(4, Order::new);
        Order a = pool.acquire();
        pool.release(a);
        Order b = pool.acquire();
        System.out.println("acquire after release gives the same object back: " + (a == b));
        pool.release(b);

        long checksum = 0;
        for (int i = 0; i < 1_000_000; i++) {             // warm up
            Order order = pool.acquire();
            order.id = i;
            checksum += order.id;
            pool.release(order);
        }
        long before = Jvm.allocatedBytes();
        for (int i = 0; i < 1_000_000; i++) {
            Order order = pool.acquire();
            order.id = i;
            checksum += order.id;
            pool.release(order);
        }
        System.out.println("1,000,000 acquire/release pairs allocated " + (Jvm.allocatedBytes() - before) + " bytes");

        Order[] held = new Order[6];
        for (int i = 0; i < held.length; i++) {
            held[i] = pool.acquire();                     // 6 > the pool's 4
        }
        System.out.println("holding 6 at once from a pool of 4: it had to grow " + pool.grown + " times" + (checksum > 0 ? "" : "!"));
        // acquire after release gives the same object back: true
        // 1,000,000 acquire/release pairs allocated 0 bytes
        // holding 6 at once from a pool of 4: it had to grow 2 times
    }
}
