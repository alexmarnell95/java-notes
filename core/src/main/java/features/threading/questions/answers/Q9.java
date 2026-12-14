package features.threading.questions.answers;

import java.lang.management.ManagementFactory;
import java.lang.management.ThreadMXBean;
import java.util.concurrent.CountDownLatch;

/**
 * Q9: Deadlock.
 *
 * Thread 1 holds A and waits for B. Thread 2 holds B and waits for A. Neither can ever continue.
 *
 * The four conditions (ALL must hold for a deadlock):
 * 1. Mutual exclusion: a lock can only be held by one thread.
 * 2. Hold and wait: a thread holds one lock while waiting for another.
 * 3. No preemption: a lock can't be taken away; only its holder releases it.
 * 4. Circular wait: a cycle of threads, each waiting for the next.
 *
 * The fix: always acquire locks in the SAME GLOBAL ORDER (A before B everywhere). That breaks the
 * circular wait.
 *
 * Remember:
 * - Lock ordering is the standard fix. Others are tryLock with a timeout (ReentrantLock), or holding
 *   only one lock at a time.
 * - Deadlocked threads show as BLOCKED in a thread dump, which also says which lock each one is waiting
 *   for. jstack even reports "Found one Java-level deadlock".
 * - Calling unknown code (callbacks, listeners) while holding a lock is a common hidden cause.
 */
public final class Q9 {

    private static final Object LOCK_A = new Object();
    private static final Object LOCK_B = new Object();
    private static final Object LOCK_C = new Object(); // a fresh pair for the fixed version: A and B stay held by the deadlocked threads
    private static final Object LOCK_D = new Object();

    static Thread lockInOrder(String name, Object first, Object second, CountDownLatch bothHoldFirst) {
        Thread t = new Thread(() -> {
            synchronized (first) {
                bothHoldFirst.countDown();
                try {
                    bothHoldFirst.await();   // make sure both threads hold their first lock: forces the deadlock
                } catch (InterruptedException e) {
                    return;
                }
                synchronized (second) {
                    System.out.println(name + " got both locks");
                }
            }
        }, name);
        t.setDaemon(true);                   // deadlocked threads mustn't stop the JVM from exiting
        return t;
    }

    public static void main(String[] args) throws InterruptedException {
        CountDownLatch latch = new CountDownLatch(2);
        Thread t1 = lockInOrder("t1", LOCK_A, LOCK_B, latch);
        Thread t2 = lockInOrder("t2", LOCK_B, LOCK_A, latch); // opposite order: deadlock
        t1.start();
        t2.start();
        t1.join(500);

        ThreadMXBean mx = ManagementFactory.getThreadMXBean();
        long[] deadlocked = mx.findDeadlockedThreads();
        System.out.println("deadlocked threads: " + (deadlocked == null ? 0 : deadlocked.length));

        // Fixed: both threads take C then D, in the same order. A latch that waited for both would now wait for ever
        // (t4 can't hold C while t3 does), so use one that's already open.
        CountDownLatch noWait = new CountDownLatch(0);
        Thread t3 = lockInOrder("t3", LOCK_C, LOCK_D, noWait);
        Thread t4 = lockInOrder("t4", LOCK_C, LOCK_D, noWait);
        t3.start();
        t4.start();
        t3.join();
        t4.join();
        System.out.println("fixed version finished");
    }

}
