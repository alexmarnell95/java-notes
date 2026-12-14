package features.threading.questions.answers;

/**
 * Q5: synchronized.
 *
 * synchronized gives two guarantees:
 * 1. MUTUAL EXCLUSION: only one thread at a time can hold a given lock, so the read-add-write of count++
 *    can't interleave with another thread's.
 * 2. VISIBILITY: when a thread releases a lock, everything it wrote is visible to the next thread that
 *    acquires the SAME lock.
 *
 * Remember:
 * - A synchronized instance method locks `this`. A static synchronized method locks the Class object.
 *   A synchronized block locks whatever object you name.
 * - Prefer a private final lock object: outside code can't lock on it and interfere, or deadlock you.
 * - Every access to shared mutable state, READS INCLUDED, must hold the same lock. Otherwise the
 *   visibility guarantee doesn't apply.
 * - Keep synchronized blocks short, and never do slow I/O while holding a lock.
 * - Locks are re-entrant: a thread that already holds a lock can enter another block on the same lock.
 */
public final class Q5 {

    static final class SyncMethodCounter {
        private int count;

        synchronized void increment() {
            count++;
        }

        synchronized int get() {
            return count;
        }
    }

    static final class SyncBlockCounter {
        private final Object lock = new Object();
        private int count;

        void increment() {
            synchronized (lock) {
                count++;
            }
        }

        int get() {
            synchronized (lock) {
                return count;
            }
        }
    }

    static void runTwoThreads(Runnable task) throws InterruptedException {
        Thread a = new Thread(task);
        Thread b = new Thread(task);
        a.start();
        b.start();
        a.join();
        b.join();
    }

    public static void main(String[] args) throws InterruptedException {
        SyncMethodCounter methodCounter = new SyncMethodCounter();
        runTwoThreads(() -> {
            for (int i = 0; i < 100_000; i++) {
                methodCounter.increment();
            }
        });
        SyncBlockCounter blockCounter = new SyncBlockCounter();
        runTwoThreads(() -> {
            for (int i = 0; i < 100_000; i++) {
                blockCounter.increment();
            }
        });
        System.out.println("method: " + methodCounter.get() + ", block: " + blockCounter.get()); // always 200000
    }
}
