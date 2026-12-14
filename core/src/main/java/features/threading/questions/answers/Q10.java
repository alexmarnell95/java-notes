package features.threading.questions.answers;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Q10: Virtual threads.
 *
 * Each platform thread is an OS thread (about 1 MB of stack, and expensive to create), so you keep a
 * limited pool. 10,000 tasks of 100 ms on 100 threads run in about 100 "waves": roughly 10 seconds.
 * Virtual threads are cheap JVM-managed threads. When one blocks (sleep, I/O), the JVM unmounts it from
 * its carrier OS thread, which then runs another virtual thread. All 10,000 sleep at once: about 0.1-0.3 s.
 *
 * Use virtual threads for: many concurrent tasks that spend most of their time WAITING (HTTP calls,
 * database queries, file and network I/O). Write simple blocking code, one thread per task.
 * They don't help with: CPU-bound work (you still only have N cores), or making a single task faster.
 *
 * Remember:
 * - Don't pool virtual threads: create one per task (newVirtualThreadPerTaskExecutor).
 * - Limit access to scarce resources with a Semaphore, not a small thread pool.
 * - Before Java 24, blocking inside `synchronized` "pinned" the carrier thread. Since Java 24 that's
 *   mostly fixed.
 * - Avoid putting large objects in ThreadLocals when you have millions of threads.
 */
public final class Q10 {

    static long run(ExecutorService executor, int tasks) {
        long start = System.nanoTime();
        try (executor) {                                  // close() waits for every task to finish
            for (int i = 0; i < tasks; i++) {
                executor.submit(() -> {
                    Thread.sleep(100);
                    return null;
                });
            }
        }
        return (System.nanoTime() - start) / 1_000_000;
    }

    public static void main(String[] args) {
        System.out.println("virtual threads:      " + run(Executors.newVirtualThreadPerTaskExecutor(), 10_000) + " ms");
        System.out.println("100 platform threads: " + run(Executors.newFixedThreadPool(100), 10_000) + " ms");
    }
}
