package features.keywords.questions.answers;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Q3: The trouble with static mutable state.
 *
 * `private static int nextId` is ONE counter for the whole JVM. Two problems:
 * 1. Shared between unrelated code. Tests run in the same JVM, so the second test's first order gets
 *    id 3, not 1, and whether a test passes depends on which tests ran before it. The same happens with
 *    two independent order books in one process: they share a counter they shouldn't.
 * 2. Not thread-safe. nextId++ is read, add, write (threading Q4): two threads can read the same value
 *    and hand out the SAME id twice.
 *
 * Fixes:
 * - Thread safety: an AtomicLong (incrementAndGet is one atomic step).
 * - Sharing: don't make it static at all. Make the counter an object (IdGenerator) and give each
 *   OrderBook, or each test, its own. This is dependency injection in miniature, and it's how Spring
 *   apps avoid static state.
 * Static is fine for things that are truly global and never change (constants), or that are safely
 * shared on purpose (a static final logger, a cache that's designed for it).
 *
 * Remember:
 * - Static mutable state is global state: shared by every test, instance and thread.
 * - count++ on a shared field is not atomic: use AtomicLong/AtomicInteger.
 * - Prefer passing in an object (like IdGenerator) over static state.
 */
public final class Q3 {

    static final class StaticOrder {
        private static int nextId = 1;
        final int id;

        StaticOrder() {
            id = nextId++;                                  // read, add, write: not atomic
        }
    }

    /** The fix: an object holding the counter, thread-safe with AtomicLong. */
    static final class IdGenerator {
        private final AtomicLong next = new AtomicLong();

        long nextId() {
            return next.incrementAndGet();
        }
    }

    static final class Order {
        final long id;

        Order(IdGenerator ids) {
            this.id = ids.nextId();
        }
    }

    public static void main(String[] args) throws InterruptedException {
        // problem 1: two "tests" that each expect the first id to be 1
        System.out.println("test A's first order id: " + new StaticOrder().id);
        new StaticOrder();
        System.out.println("test B's first order id: " + new StaticOrder().id + "  (expected 1)");

        // problem 2: 4 threads, 100,000 orders each, ids collected in a set
        Set<Integer> staticIds = ConcurrentHashMap.newKeySet();
        Thread[] threads = new Thread[4];
        for (int t = 0; t < threads.length; t++) {
            threads[t] = new Thread(() -> {
                for (int i = 0; i < 100_000; i++) {
                    staticIds.add(new StaticOrder().id);
                }
            });
            threads[t].start();
        }
        for (Thread thread : threads) {
            thread.join();
        }
        System.out.printf("static int counter: 400,000 orders, %,d distinct ids (%,d duplicates)%n",
                staticIds.size(), 400_000 - staticIds.size());

        IdGenerator ids = new IdGenerator();
        Set<Long> fixedIds = ConcurrentHashMap.newKeySet();
        for (int t = 0; t < threads.length; t++) {
            threads[t] = new Thread(() -> {
                for (int i = 0; i < 100_000; i++) {
                    fixedIds.add(new Order(ids).id);
                }
            });
            threads[t].start();
        }
        for (Thread thread : threads) {
            thread.join();
        }
        System.out.printf("IdGenerator:        400,000 orders, %,d distinct ids%n", fixedIds.size());
        System.out.println("a fresh IdGenerator per test starts at " + new Order(new IdGenerator()).id + " every time");
        // test A's first order id: 1
        // test B's first order id: 3  (expected 1)
        // static int counter: 400,000 orders, 369,107 distinct ids (30,893 duplicates)   <- varies per run
        // IdGenerator:        400,000 orders, 400,000 distinct ids
        // a fresh IdGenerator per test starts at 1 every time
    }
}
