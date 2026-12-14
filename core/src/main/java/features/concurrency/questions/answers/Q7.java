package features.concurrency.questions.answers;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Q7: CountDownLatch and Semaphore.
 *
 * CountDownLatch(n): threads call countDown(), and await() blocks until the count reaches 0. It's
 * one-shot: it can't be reset. Use it for "wait until N things have happened".
 *
 * Semaphore(n): n PERMITS. acquire() takes one, waiting if none are free. release() gives one back.
 * Use it to limit how many threads use a resource at once.
 *
 * Remember:
 * - Always release a semaphore permit in a finally block.
 * - CyclicBarrier: N threads wait for EACH OTHER at a barrier, and it can be reused. Phaser is a more
 *   flexible version.
 * - A Semaphore is the right way to limit concurrency with virtual threads. Don't shrink the thread pool.
 */
public final class Q7 {

    public static void main(String[] args) throws InterruptedException {
        CountDownLatch started = new CountDownLatch(3);
        for (String service : new String[] {"database", "cache", "web"}) {
            new Thread(() -> {
                System.out.println(service + " started");
                started.countDown();
            }).start();
        }
        if (started.await(2, TimeUnit.SECONDS)) {
            System.out.println("all services up");
        }

        Semaphore connections = new Semaphore(2);
        AtomicInteger inUse = new AtomicInteger();
        try (ExecutorService pool = Executors.newFixedThreadPool(6)) {
            for (int i = 1; i <= 6; i++) {
                int task = i;
                pool.submit(() -> {
                    connections.acquire();
                    try {
                        System.out.println("task " + task + " using a connection (in use: " + inUse.incrementAndGet() + ")");
                        Thread.sleep(50);
                        inUse.decrementAndGet();
                    } finally {
                        connections.release();
                    }
                    return null;
                });
            }
        }
    }
}
