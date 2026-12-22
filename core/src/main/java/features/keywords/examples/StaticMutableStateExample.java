package features.keywords.examples;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * The trouble with static MUTABLE fields: there's one copy for the whole program, so
 * - every caller affects every other. Tests pass or fail depending on which ran first.
 * - every thread shares it. total++ is three steps (read, add, write), so updates get lost.
 *
 * The fix: put the state in an ordinary object and pass it in. Each test makes its own, and the object can
 * be made thread-safe in one place.
 */
public final class StaticMutableStateExample {

    static final class StaticVisits {
        static int total;

        static void record() {
            total++;
        }
    }

    static final class Visits {                               // an ordinary object
        private final AtomicInteger total = new AtomicInteger(); // thread-safe

        void record() {
            total.incrementAndGet();
        }

        int total() {
            return total.get();
        }
    }

    static final class Page {
        private final Visits visits;

        Page(Visits visits) {                                 // passed in, not reached for
            this.visits = visits;
        }

        void open() {
            visits.record();
        }
    }

    static void onFourThreads(Runnable task) throws InterruptedException {
        List<Thread> threads = new ArrayList<>();
        for (int t = 0; t < 4; t++) {
            Thread thread = new Thread(() -> {
                for (int i = 0; i < 100_000; i++) {
                    task.run();
                }
            });
            thread.start();
            threads.add(thread);
        }
        for (Thread thread : threads) {
            thread.join();
        }
    }

    public static void main(String[] args) throws InterruptedException {
        StaticVisits.record();
        System.out.println("test A expects 1, got " + StaticVisits.total);  // test A expects 1, got 1
        StaticVisits.record();
        System.out.println("test B expects 1, got " + StaticVisits.total);  // test B expects 1, got 2

        StaticVisits.total = 0;
        onFourThreads(StaticVisits::record);
        System.out.println("static:  " + StaticVisits.total);               // usually well under 400000

        Visits visits = new Visits();
        Page page = new Page(visits);
        onFourThreads(page::open);
        System.out.println("object:  " + visits.total());                   // object:  400000

        Visits fresh = new Visits();                                        // a new test, a new counter
        new Page(fresh).open();
        System.out.println("test C expects 1, got " + fresh.total());       // test C expects 1, got 1

        // To check generated ids are unique across threads, collect them in a thread-safe Set
        Set<Integer> ids = ConcurrentHashMap.newKeySet();
        AtomicInteger next = new AtomicInteger();
        onFourThreads(() -> ids.add(next.incrementAndGet()));
        System.out.println("distinct ids: " + ids.size());                  // distinct ids: 400000
    }
}
