package features.concurrency.examples;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/**
 * Callable + Future: run a task that returns a value, and fetch the result later.
 */
public final class FutureExample {

    public static void main(String[] args) throws InterruptedException, ExecutionException {
        try (ExecutorService pool = Executors.newSingleThreadExecutor()) {
            Future<Integer> answer = pool.submit(() -> 6 * 7);  // a Callable<Integer>
            System.out.println("doing other work...");
            System.out.println("answer = " + answer.get());    // blocks until ready

            Future<?> failing = pool.submit(() -> {
                throw new IllegalStateException("boom");
            });
            try {
                failing.get();
            } catch (ExecutionException e) {
                System.out.println("task failed: " + e.getCause().getMessage()); // the real exception is the cause
            }
        }
    }
}
