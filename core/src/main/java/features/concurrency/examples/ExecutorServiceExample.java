package features.concurrency.examples;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * ExecutorService: submit tasks to a pool of reusable threads. try-with-resources shuts it down and waits.
 */
public final class ExecutorServiceExample {

    public static void main(String[] args) {
        try (ExecutorService pool = Executors.newFixedThreadPool(3)) {
            for (int i = 1; i <= 5; i++) {
                int id = i;
                pool.submit(() -> System.out.println("task " + id + " on " + Thread.currentThread().getName()));
            }
        } // close(): shutdown() + wait for tasks to finish
    }
}
