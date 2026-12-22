package features.threading.examples;

import java.util.ArrayList;
import java.util.List;

/**
 * synchronized: only one thread at a time runs code guarded by the same lock. It guarantees two things:
 * - MUTUAL EXCLUSION: no other thread sees or makes a half-finished change.
 * - VISIBILITY: a thread that takes the lock sees everything written before it was last released.
 *
 * On a method, the lock is the object itself (this), or the Class object for a static method. A block with a
 * private lock object is safer, since no outside code can lock on it, and can cover just the lines that need it.
 */
public final class SynchronizedExample {

    /** Two fields that must change together: the lock keeps them consistent. */
    static final class Stats {
        private int count;
        private int total;

        synchronized void record(int value) {  // method form: locks on `this`
            count++;
            total += value;
        }

        synchronized double average() {        // reads must use the same lock as writes
            return count == 0 ? 0 : (double) total / count;
        }

        synchronized int count() {
            return count;
        }
    }

    static final class Log {
        private final Object lock = new Object();
        private final List<String> lines = new ArrayList<>();

        void add(String line) {
            String tidy = line.trim();         // slow or unshared work can stay outside the lock
            synchronized (lock) {              // block form, with a private lock
                lines.add(tidy);
            }
        }

        int size() {
            synchronized (lock) {
                return lines.size();
            }
        }
    }

    static void onTwoThreads(Runnable task) throws InterruptedException {
        Thread a = new Thread(task);
        Thread b = new Thread(task);
        a.start();
        b.start();
        a.join();
        b.join();
    }

    public static void main(String[] args) throws InterruptedException {
        Stats stats = new Stats();
        Log log = new Log();
        onTwoThreads(() -> {
            for (int i = 0; i < 50_000; i++) {
                stats.record(4);
                log.add(" x ");
            }
        });
        System.out.println(stats.count() + " " + stats.average()); // 100000 4.0
        System.out.println(log.size());                            // 100000
    }
}
