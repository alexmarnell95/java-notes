package algorithms.objectpool.examples;

import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * A fixed-size, single-threaded object pool (the version from Q1/Q2).
 *
 * - All objects are created up front by the factory: acquire() and release() never allocate.
 * - Free objects are kept on an array-based stack: the most recently released (cache-warm) one is reused first.
 * - acquire() returns null when the pool is exhausted (the caller decides: wait, drop, or fail).
 * - release() resets the object, and refuses objects that weren't taken from this pool or were already released.
 * Not thread-safe: one pool per thread, or see Q3/Q5 for cross-thread designs.
 */
public final class ObjectPool<T> {

    private final Object[] free;
    private final java.util.IdentityHashMap<T, Boolean> inUse;      // debug tracking: only if checks are on
    private final Consumer<T> reset;
    private int size;

    public ObjectPool(int capacity, Supplier<T> factory, Consumer<T> reset, boolean debugChecks) {
        this.free = new Object[capacity];
        this.reset = reset;
        this.inUse = debugChecks ? new java.util.IdentityHashMap<>(capacity * 2) : null;
        for (int i = 0; i < capacity; i++) {
            free[size++] = factory.get();
        }
    }

    /** Returns a free object, or null if all are in use. */
    @SuppressWarnings("unchecked")
    public T acquire() {
        if (size == 0) {
            return null;
        }
        T object = (T) free[--size];
        free[size] = null;
        if (inUse != null) {
            inUse.put(object, Boolean.TRUE);
        }
        return object;
    }

    /** Resets the object and returns it to the pool. Don't use it afterwards. */
    public void release(T object) {
        if (inUse != null && inUse.remove(object) == null) {
            throw new IllegalStateException("released twice, or not from this pool: " + object);
        }
        if (size == free.length) {
            throw new IllegalStateException("pool is already full: " + object);
        }
        reset.accept(object);
        free[size++] = object;
    }

    public int available() {
        return size;
    }

    public static void main(String[] args) {
        ObjectPool<StringBuilder> pool = new ObjectPool<>(2, StringBuilder::new, sb -> sb.setLength(0), true);
        StringBuilder text = pool.acquire();
        text.append("hello");
        System.out.println(text + ", available " + pool.available());   // hello, available 1
        pool.release(text);
        System.out.println("after release: available " + pool.available() + ", reset to \"" + pool.acquire() + "\"");   // 2, ""
    }
}
