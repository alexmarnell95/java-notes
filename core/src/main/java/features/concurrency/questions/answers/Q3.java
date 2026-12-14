package features.concurrency.questions.answers;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.LongAdder;

/**
 * Q3: Atomic variables.
 *
 * AtomicInteger.incrementAndGet() does read-add-write as ONE atomic step, using a CPU instruction called
 * compare-and-set (CAS), so no updates are lost and no lock is needed.
 *
 * compareAndSet(expected, newValue) sets the value only if it currently equals `expected`, and returns
 * whether it did. The standard pattern is a loop: read, compute, CAS, retry if another thread got there
 * first. updateAndGet / accumulateAndGet wrap that loop for you.
 *
 * LongAdder: under HEAVY contention (many threads incrementing the same counter), threads repeatedly
 * fail their CAS and retry. LongAdder spreads the count over several cells and adds them up when you
 * call sum(). Increments are much faster; reading is slightly slower and not an exact snapshot.
 *
 * Remember:
 * - Atomic* classes: lock-free, thread-safe single variables. They are AtomicInteger, AtomicLong,
 *   AtomicBoolean and AtomicReference.
 * - Use LongAdder for counters that are written often and read rarely (metrics, statistics).
 * - Atomics protect ONE variable. Keeping two variables consistent with each other needs a lock.
 */
public final class Q3 {

    static final AtomicInteger MAX = new AtomicInteger(Integer.MIN_VALUE);

    static void recordValue(int value) {
        int current;
        do {
            current = MAX.get();
            if (value <= current) {
                return;                                        // nothing to do
            }
        } while (!MAX.compareAndSet(current, value));          // another thread changed it: retry
        // Shorter, same effect: MAX.accumulateAndGet(value, Math::max);
    }

    public static void main(String[] args) {
        AtomicInteger count = new AtomicInteger();
        LongAdder adder = new LongAdder();
        try (ExecutorService pool = Executors.newFixedThreadPool(4)) {
            for (int t = 0; t < 4; t++) {
                int seed = t;
                pool.submit(() -> {
                    for (int i = 0; i < 50_000; i++) {
                        count.incrementAndGet();
                        adder.increment();
                        recordValue((i * 31 + seed) % 99_991);
                    }
                });
            }
        }
        System.out.println("AtomicInteger: " + count.get() + ", LongAdder: " + adder.sum() + ", max: " + MAX.get());
    }
}
