package features.concurrency.examples;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.atomic.LongAdder;

/**
 * Atomic variables: lock-free thread-safe updates of a single value.
 *
 * They're built on compareAndSet(expected, new): "if the value is still what I read, change it; otherwise
 * tell me". For your own rule, use it in a loop: read, work out the new value, try to set it, and start
 * again if another thread got in first.
 *
 * LongAdder is faster when many threads update one counter all the time (it spreads the count over several
 * cells), but reading it is slower and there's no compareAndSet. Use it for statistics.
 */
public final class AtomicExample {

    static final AtomicInteger LOWEST = new AtomicInteger(Integer.MAX_VALUE);

    /** Keeps the lowest price seen. Safe from any number of threads. */
    static void offer(int price) {
        int current = LOWEST.get();
        while (price < current) {
            if (LOWEST.compareAndSet(current, price)) {
                return;                                  // nobody changed it in between: done
            }
            current = LOWEST.get();                      // somebody did: look again, and maybe stop
        }
    }

    public static void main(String[] args) throws InterruptedException {
        AtomicInteger counter = new AtomicInteger();
        counter.incrementAndGet();                       // 1: a safe ++counter
        counter.addAndGet(5);                            // 6
        counter.updateAndGet(x -> x * 2);                // 12: runs a compareAndSet loop for you
        boolean swapped = counter.compareAndSet(12, 100);
        System.out.println(counter.get() + " " + swapped); // 100 true

        AtomicReference<String> status = new AtomicReference<>("NEW");
        status.compareAndSet("NEW", "RUNNING");          // only moves on from NEW once
        System.out.println(status.get());                // RUNNING

        AtomicInteger clicks = new AtomicInteger();
        LongAdder hits = new LongAdder();
        List<Thread> threads = new ArrayList<>();
        for (int t = 0; t < 4; t++) {
            int id = t;
            Thread thread = new Thread(() -> {
                for (int i = 0; i < 50_000; i++) {
                    clicks.incrementAndGet();
                    hits.increment();
                    offer(1_000_000 - i + id);           // the lowest anyone offers is 950001 (i = 49999, id = 0)
                }
            });
            thread.start();
            threads.add(thread);
        }
        for (Thread thread : threads) {
            thread.join();
        }
        System.out.println(clicks.get() + " " + hits.sum()); // 200000 200000
        System.out.println(LOWEST.get());                // 950001
    }
}
