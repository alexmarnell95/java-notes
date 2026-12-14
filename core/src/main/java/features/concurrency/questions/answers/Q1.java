package features.concurrency.questions.answers;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * Q1: ExecutorService.
 *
 * Why executors: creating a thread per task is expensive, and unbounded (10,000 tasks would mean 10,000
 * threads). An executor REUSES a fixed set of threads, queues the extra tasks, and separates WHAT to run
 * (the task) from HOW it's run (the threads).
 *
 * shutdown()    : accept no new tasks; let queued and running tasks finish.
 * shutdownNow() : accept no new tasks; interrupt running tasks; return the queued ones that never started.
 *
 * Remember:
 * - Always shut executors down, or their threads keep the JVM alive. Since Java 19, ExecutorService is
 *   AutoCloseable: try-with-resources calls close(), which shuts down and waits.
 * - Common factories: newFixedThreadPool(n), newCachedThreadPool(), newSingleThreadExecutor(),
 *   newVirtualThreadPerTaskExecutor(), newScheduledThreadPool(n).
 * - The usual shutdown pattern is shutdown() then awaitTermination(timeout), and shutdownNow() if it
 *   times out.
 */
public final class Q1 {

    public static void main(String[] args) throws InterruptedException {
        ExecutorService pool = Executors.newFixedThreadPool(2);
        for (int i = 1; i <= 5; i++) {
            int task = i;
            pool.submit(() -> System.out.println("task " + task + " on " + Thread.currentThread().getName()));
        }
        pool.shutdown();
        if (!pool.awaitTermination(5, TimeUnit.SECONDS)) {
            pool.shutdownNow();
        }
        System.out.println("pool terminated: " + pool.isTerminated());
    }
}
