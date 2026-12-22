package features.threading.examples;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Virtual threads: one cheap thread per task, ideal for work that mostly WAITS (network, database, files).
 * While a virtual thread is blocked, it gives its real (platform) thread to another one, so thousands can
 * wait at once. A pool of 50 platform threads can only have 50 tasks waiting at a time.
 *
 * They don't help CPU-heavy work: that's limited by the number of cores. Don't pool them, just create one
 * per task. To limit how many run at once, use a Semaphore.
 */
public final class VirtualThreadsExample {

    static int run(ExecutorService executor, int tasks) {
        AtomicInteger done = new AtomicInteger();
        long start = System.nanoTime();
        try (executor) {                                 // closing it waits for every task
            for (int i = 0; i < tasks; i++) {
                executor.submit(() -> {
                    Thread.sleep(20);                    // blocking is cheap on a virtual thread
                    return done.incrementAndGet();       // returning a value makes this a Callable, so sleep needs no catch
                });
            }
        }
        System.out.println(done.get() + " tasks in " + (System.nanoTime() - start) / 1_000_000 + " ms");
        return done.get();
    }

    public static void main(String[] args) {
        run(Executors.newVirtualThreadPerTaskExecutor(), 2_000);  // a little over 20 ms: all waiting at once
        run(Executors.newFixedThreadPool(50), 2_000);             // at least 800 ms: 2000 / 50 rounds of 20 ms
    }
}
