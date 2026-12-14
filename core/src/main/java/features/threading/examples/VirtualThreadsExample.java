package features.threading.examples;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Virtual threads: one cheap thread per task, ideal for blocking I/O-style work.
 */
public final class VirtualThreadsExample {

    public static void main(String[] args) {
        AtomicInteger done = new AtomicInteger();
        long start = System.nanoTime();
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            for (int i = 0; i < 10_000; i++) {
                executor.submit(() -> {
                    Thread.sleep(50);            // blocking is cheap on a virtual thread
                    done.incrementAndGet();
                    return null;
                });
            }
        }                                        // waits for every task
        System.out.println(done.get() + " tasks in " + (System.nanoTime() - start) / 1_000_000 + " ms");
    }
}
