package features.memorymodel.questions.answers;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Q6: Putting it together: data races vs race conditions.
 *
 * DATA RACE (a JMM term): two threads access the same variable, at least one writes, and there's no
 * happens-before between them. The result: stale values, reordering, torn longs (Q1-Q4).
 * RACE CONDITION (a logic bug): the result depends on the timing of threads, even if every access is
 * properly synchronised. Classic shape: CHECK-THEN-ACT ("if absent, create") or READ-MODIFY-WRITE.
 *
 * The lazy cache below uses a volatile field, so it has NO data races, but the check and the act are
 * separate steps. Several threads all see null, and all do the expensive work. The fix makes the
 * check-and-act ONE atomic step:
 *   AtomicReference.compareAndSet(null, value)   set it only if it's still null. One thread wins,
 *                                                 and the others use the winner's value.
 *   map.computeIfAbsent(key, k -> load(k))        the same for maps (ConcurrentHashMap runs it once per key)
 * (compareAndSet can still COMPUTE more than once, but only one result is ever used. To compute exactly
 * once, use computeIfAbsent, a lock, or Q5's holder idiom.)
 *
 * Remember:
 * - No data race does NOT mean correct. Check-then-act and read-modify-write need ATOMIC operations or a lock.
 * - compareAndSet / computeIfAbsent / putIfAbsent make check-then-act atomic.
 * - Think "what if another thread runs between these two lines?" for every shared-state decision.
 */
public final class Q6 {

    static final AtomicInteger expensiveCalls = new AtomicInteger();

    static String expensiveLoad() {
        expensiveCalls.incrementAndGet();
        try {
            Thread.sleep(20);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return "rates-v1-" + Thread.currentThread().getName();
    }

    static volatile String volatileCache;

    static String racyGet() {
        if (volatileCache == null) {                     // check...
            volatileCache = expensiveLoad();             // ...then act: other threads can get in between
        }
        return volatileCache;
    }

    static final AtomicReference<String> atomicCache = new AtomicReference<>();

    static String casGet() {
        String current = atomicCache.get();
        if (current != null) {
            return current;
        }
        atomicCache.compareAndSet(null, expensiveLoad());   // only the first one sticks
        return atomicCache.get();                           // everyone returns the winner's value
    }

    static List<String> callFromThreads(java.util.function.Supplier<String> getter) throws InterruptedException {
        List<String> results = java.util.Collections.synchronizedList(new ArrayList<>());
        CountDownLatch start = new CountDownLatch(1);
        List<Thread> threads = new ArrayList<>();
        for (int t = 0; t < 8; t++) {
            threads.add(Thread.ofPlatform().name("t" + t).start(() -> {
                try {
                    start.await();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                results.add(getter.get());
            }));
        }
        start.countDown();                                  // release all 8 at once
        for (Thread thread : threads) {
            thread.join();
        }
        return results;
    }

    public static void main(String[] args) throws InterruptedException {
        List<String> racy = callFromThreads(Q6::racyGet);
        System.out.println("volatile check-then-act: " + expensiveCalls.get() + " loads, "
                + racy.stream().distinct().count() + " different values returned");
        expensiveCalls.set(0);
        List<String> cas = callFromThreads(Q6::casGet);
        System.out.println("compareAndSet:           " + expensiveCalls.get() + " loads, "
                + cas.stream().distinct().count() + " different value returned");
        // volatile check-then-act: 8 loads, 8 different values returned  (callers disagree!)
        // compareAndSet:           8 loads, 1 different value returned   (wasted work, but everyone agrees)
    }
}
