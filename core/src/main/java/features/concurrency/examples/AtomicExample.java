package features.concurrency.examples;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.atomic.LongAdder;

/**
 * Atomic variables: lock-free thread-safe updates of a single value.
 */
public final class AtomicExample {

    public static void main(String[] args) {
        AtomicInteger counter = new AtomicInteger();
        counter.incrementAndGet();                       // 1
        counter.addAndGet(5);                            // 6
        counter.updateAndGet(x -> x * 2);                // 12
        boolean swapped = counter.compareAndSet(12, 100); // true: was 12, now 100
        System.out.println(counter.get() + " " + swapped);

        AtomicReference<String> status = new AtomicReference<>("NEW");
        status.compareAndSet("NEW", "RUNNING");          // only moves on from NEW once
        System.out.println(status.get());

        LongAdder hits = new LongAdder();                // best for counters many threads hit at once
        hits.increment();
        hits.add(10);
        System.out.println(hits.sum());                  // 11
    }
}
