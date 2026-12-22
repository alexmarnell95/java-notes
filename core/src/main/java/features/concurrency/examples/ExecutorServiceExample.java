package features.concurrency.examples;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * ExecutorService: submit tasks to a pool of reusable threads. Better than creating Threads yourself: it
 * reuses them (creating one is slow), limits how many run, queues the rest, and can return results.
 *
 *   shutdown()             no new tasks, but finishes the queued ones. Doesn't wait
 *   awaitTermination(...)  waits for them; false if time runs out
 *   shutdownNow()          interrupts running tasks, and returns the queued ones that never ran
 *   close()                shutdown() + wait. Called by try-with-resources (Java 19+)
 *
 * If you never shut a pool down, its threads keep the program running.
 */
public final class ExecutorServiceExample {

    public static void main(String[] args) throws InterruptedException {
        try (ExecutorService pool = Executors.newFixedThreadPool(3)) {
            for (int i = 1; i <= 5; i++) {
                int id = i;
                pool.submit(() -> System.out.println("task " + id + " on " + Thread.currentThread().getName()));
            }
        } // close(): shutdown() + wait for tasks to finish

        ExecutorService byHand = Executors.newFixedThreadPool(1);  // the same by hand, with a time limit
        byHand.submit(() -> System.out.println("last job"));
        byHand.shutdown();
        if (!byHand.awaitTermination(5, TimeUnit.SECONDS)) {
            byHand.shutdownNow();                                  // took too long: interrupt what's left
        }
        System.out.println("finished: " + byHand.isTerminated());  // finished: true
    }
}
