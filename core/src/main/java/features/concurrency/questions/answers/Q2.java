package features.concurrency.questions.answers;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

/**
 * Q2: Callable and Future.
 *
 * Runnable.run() returns nothing and can't throw checked exceptions.
 * Callable.call() RETURNS a value and CAN throw checked exceptions.
 * submit() returns a Future: a handle to a result that may not exist yet.
 *
 * Remember:
 * - future.get() BLOCKS until the result is ready. get(timeout, unit) throws TimeoutException if it
 *   takes too long.
 * - An exception thrown in the task comes back from get() wrapped in an ExecutionException. Call
 *   getCause() to see the real one.
 * - cancel(true) interrupts the task if it's running. isDone() and isCancelled() report its state.
 * - invokeAll(tasks) submits several and waits for all of them. invokeAny returns the first success.
 */
public final class Q2 {

    static Callable<Integer> sum(int from, int to) {
        return () -> {
            int total = 0;
            for (int i = from; i <= to; i++) {
                total += i;
            }
            return total;
        };
    }

    public static void main(String[] args) throws InterruptedException, ExecutionException {
        try (ExecutorService pool = Executors.newFixedThreadPool(3)) {
            List<Future<Integer>> futures = new ArrayList<>();
            futures.add(pool.submit(sum(1, 100)));
            futures.add(pool.submit(sum(101, 200)));
            futures.add(pool.submit(sum(201, 300)));
            int total = 0;
            for (Future<Integer> f : futures) {
                total += f.get();                                 // waits for each result
            }
            System.out.println("total = " + total);              // 45150

            Future<String> slow = pool.submit(() -> {
                Thread.sleep(5_000);
                return "finally";
            });
            try {
                slow.get(200, TimeUnit.MILLISECONDS);
            } catch (TimeoutException e) {
                System.out.println("timed out; cancelling: " + slow.cancel(true));
            }
            System.out.println("cancelled? " + slow.isCancelled());
        }
    }
}
