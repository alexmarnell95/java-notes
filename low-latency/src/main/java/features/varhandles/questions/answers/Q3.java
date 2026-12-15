package features.varhandles.questions.answers;

import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;
import java.util.ArrayList;
import java.util.List;

/**
 * Q3: Atomic updates: compareAndSet, getAndAdd and friends.
 *
 * VarHandles have the same atomic operations as the Atomic* classes, on an ordinary field:
 *   getAndAdd(obj, delta)              atomic +=, returns the OLD value (add 1 to get incrementAndGet)
 *   getAndSet(obj, value)              atomic swap
 *   compareAndSet(obj, expected, new)  set only if the current value == expected. Returns true/false.
 *   compareAndExchange(obj, exp, new)  the same, but returns the WITNESS value (what was actually
 *                                      there), so on failure you don't need another read
 *   weakCompareAndSet(...)             may fail SPURIOUSLY (even when the value matched). Can be cheaper
 *                                      on ARM. Fine inside a retry loop, wrong for a one-shot attempt.
 * For objects, compareAndSet compares REFERENCES (==), not equals().
 *
 * Why not just an AtomicLong field? An AtomicLong is a separate object: an extra 16-24 bytes, and an
 * extra pointer to follow (a likely cache miss) on every access. A VarHandle works on a field INSIDE your
 * object. That matters when you have millions of them, or for hot fields in low-latency structures.
 * This is what the JDK's own concurrent classes (ConcurrentHashMap, AtomicLong itself...) do internally.
 *
 * Remember:
 * - getAndAdd, getAndSet, compareAndSet, compareAndExchange: atomic, volatile-strength.
 * - Use weakCompareAndSet only in a loop that retries.
 * - VarHandle on a field = an atomic without the extra object (fewer bytes, fewer cache misses).
 */
public final class Q3 {

    static final class Stats {
        private long count;                       // a plain field, updated atomically via the VarHandle
        private String firstError;                // set at most once
    }

    private static final VarHandle COUNT;
    private static final VarHandle FIRST_ERROR;

    static {
        try {
            MethodHandles.Lookup lookup = MethodHandles.lookup();
            COUNT = lookup.findVarHandle(Stats.class, "count", long.class);
            FIRST_ERROR = lookup.findVarHandle(Stats.class, "firstError", String.class);
        } catch (ReflectiveOperationException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    public static void main(String[] args) throws InterruptedException {
        Stats stats = new Stats();
        List<Thread> threads = new ArrayList<>();
        for (int t = 0; t < 4; t++) {
            int id = t;
            threads.add(Thread.ofPlatform().start(() -> {
                for (int i = 0; i < 100_000; i++) {
                    COUNT.getAndAdd(stats, 1L);
                }
                FIRST_ERROR.compareAndSet(stats, null, "error from thread " + id);   // only the first one wins
            }));
        }
        for (Thread thread : threads) {
            thread.join();
        }
        System.out.printf("count: %,d%n", stats.count);
        System.out.println("firstError: " + stats.firstError);

        long witness = (long) COUNT.compareAndExchange(stats, 0L, 99L);           // expected 0, but it's 400,000
        System.out.printf("compareAndExchange failed: the value was %,d, so nothing changed%n", witness);

        long current;
        do {                                                                       // the classic CAS loop
            current = (long) COUNT.getVolatile(stats);
        } while (!COUNT.weakCompareAndSet(stats, current, current * 2));           // weak: fine in a loop
        System.out.printf("doubled with a CAS loop: %,d%n", stats.count);
        // count: 400,000
        // firstError: error from thread N   (whichever got there first)
        // compareAndExchange failed: the value was 400,000, so nothing changed
        // doubled with a CAS loop: 800,000
    }
}
