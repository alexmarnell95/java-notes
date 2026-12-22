package features.threading.examples;

import java.util.concurrent.CountDownLatch;

/**
 * The six thread states:
 *   NEW            created, start() not called yet
 *   RUNNABLE       running, or ready to run and waiting for a CPU
 *   BLOCKED        waiting to enter a synchronized block that another thread holds
 *   WAITING        waiting with no time limit: wait(), join(), LockSupport.park()
 *   TIMED_WAITING  waiting with a time limit: sleep(ms), wait(ms), join(ms)
 *   TERMINATED     run() has finished
 */
public final class ThreadStatesExample {

    public static void main(String[] args) throws InterruptedException {
        Object lock = new Object();
        Thread blocked = new Thread(() -> {
            synchronized (lock) {
                System.out.println("got the lock");
            }
        });
        System.out.println(blocked.getState());            // NEW
        synchronized (lock) {                              // main holds the lock...
            blocked.start();
            Thread.sleep(50);                              // ...giving the thread time to reach it
            System.out.println(blocked.getState());        // BLOCKED
        }
        blocked.join();
        System.out.println(blocked.getState());            // TERMINATED

        CountDownLatch gate = new CountDownLatch(1);
        Thread waiting = new Thread(() -> {
            try {
                gate.await();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });
        waiting.start();
        Thread.sleep(50);
        System.out.println(waiting.getState());            // WAITING
        gate.countDown();
        waiting.join();
    }
}
