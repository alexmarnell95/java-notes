package features.concurrency.examples;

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
 * Callable + Future: run a task that returns a value, and fetch the result later.
 *
 * Runnable: run() returns nothing and can't throw checked exceptions.
 * Callable<V>: call() returns a V, and can throw any exception.
 */
public final class FutureExample {

    /** A method that builds a task. Nothing runs until it's submitted. */
    static Callable<Integer> countLetters(String text, char letter) {
        return () -> (int) text.chars().filter(c -> c == letter).count();
    }

    public static void main(String[] args) throws InterruptedException, ExecutionException {
        try (ExecutorService pool = Executors.newFixedThreadPool(2)) {
            List<Future<Integer>> futures = new ArrayList<>();
            for (String text : List.of("banana", "avocado", "kiwi")) {
                futures.add(pool.submit(countLetters(text, 'a')));   // submit them all first...
            }
            int total = 0;
            for (Future<Integer> future : futures) {
                total += future.get();                               // ...then collect. get() blocks until ready
            }
            System.out.println("total = " + total);                  // total = 5

            Future<Integer> failing = pool.submit(() -> Integer.parseInt("boom"));
            try {
                failing.get();
            } catch (ExecutionException e) {                         // the real exception is the cause
                System.out.println(e.getCause());                    // java.lang.NumberFormatException: For input string: "boom"
            }

            Future<String> slow = pool.submit(() -> {
                Thread.sleep(10_000);
                return "too late";
            });
            try {
                slow.get(50, TimeUnit.MILLISECONDS);                 // wait, but not for ever
            } catch (TimeoutException e) {
                System.out.println("gave up waiting");               // gave up waiting (the task is still running)
                slow.cancel(true);                                   // true: interrupt it if it's running
            }
            System.out.println(slow.isCancelled());                  // true
        }
    }
}
