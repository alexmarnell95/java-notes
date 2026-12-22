package features.threading.examples;

import java.lang.management.ManagementFactory;
import java.util.concurrent.CountDownLatch;

/**
 * Deadlock: each thread holds a lock the other one needs, so both wait for ever. All four conditions are
 * needed:
 *   1. mutual exclusion: a lock has one owner at a time
 *   2. hold and wait: a thread keeps one lock while waiting for another
 *   3. no preemption: locks can't be taken away
 *   4. circular wait: A waits for B, and B waits for A
 *
 * The usual fix breaks number 4: every thread takes the locks in the SAME order (here, lowest id first).
 */
public final class DeadlockExample {

    record Plate(int id) {
    }

    static Thread start(Plate first, Plate second, CountDownLatch bothHaveOne) {
        Thread thread = new Thread(() -> {
            synchronized (first) {
                bothHaveOne.countDown();
                awaitQuietly(bothHaveOne);               // wait until the other thread has its first plate too
                synchronized (second) {
                    System.out.println("never reached");
                }
            }
        });
        thread.setDaemon(true);                          // so the stuck threads don't keep the program running
        thread.start();
        return thread;
    }

    static Thread startOrdered(Plate a, Plate b) {
        Plate first = a.id() < b.id() ? a : b;           // the same order, whichever way round they're passed
        Plate second = first == a ? b : a;
        Thread thread = new Thread(() -> {
            synchronized (first) {                       // no latch: only one thread can hold `first`, so waiting
                synchronized (second) {                  // here for the other thread would itself hang
                    System.out.println("got both");
                }
            }
        });
        thread.start();
        return thread;
    }

    static void awaitQuietly(CountDownLatch latch) {
        try {
            latch.await();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public static void main(String[] args) throws InterruptedException {
        Plate one = new Plate(1);
        Plate two = new Plate(2);
        CountDownLatch bothHaveOne = new CountDownLatch(2);
        start(one, two, bothHaveOne);
        start(two, one, bothHaveOne);                    // the opposite order
        Thread.sleep(200);                               // give them time to get stuck
        long[] stuck = ManagementFactory.getThreadMXBean().findDeadlockedThreads(); // null if there are none
        System.out.println("deadlocked: " + (stuck == null ? 0 : stuck.length)); // deadlocked: 2

        Plate three = new Plate(3);                      // new objects: plates 1 and 2 stay locked for ever
        Plate four = new Plate(4);
        Thread a = startOrdered(three, four);
        Thread b = startOrdered(four, three);
        a.join();
        b.join();
        System.out.println("both finished");             // both finished
    }
}
