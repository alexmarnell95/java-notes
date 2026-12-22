package features.concurrency.examples;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * CompletableFuture: chain async steps, combine results and handle errors without blocking in between.
 *
 *   supplyAsync(task)        start it on another thread
 *   thenApply(f)             transform the result (like map)
 *   thenCompose(f)           f starts another future (like flatMap)
 *   thenCombine(other, f)    when both are done, combine them
 *   exceptionally(f)         on failure, use a fallback
 *   handle(f)                called either way, with (result, exception): one of them is null
 *   orTimeout(n, unit)       fail with a TimeoutException if it's too slow
 *   allOf(a, b, ...)         done when all of them are. Returns no results: join() each one afterwards
 *   join()                   wait for the result. Like get(), but without checked exceptions
 *
 * Exceptions usually arrive wrapped in a CompletionException: the real one is getCause().
 */
public final class CompletableFutureExample {

    static CompletableFuture<Integer> temperature(String city) {
        return CompletableFuture.supplyAsync(() -> {
            pause(50);                                          // pretend it's a slow network call
            if (city.equals("Atlantis")) {
                throw new IllegalArgumentException("no such city");
            }
            return city.length() * 3;
        });
    }

    static void pause(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(e);                 // a Supplier can't throw checked exceptions
        }
    }

    public static void main(String[] args) {
        String warmer = temperature("Rome")                     // both are already running, at the same time
                .thenCombine(temperature("Lisbon"), Math::max)
                .thenApply(t -> "warmest is " + t)
                .join();                                        // wait at the very end
        System.out.println(warmer);                             // warmest is 18

        int fallback = temperature("Atlantis").exceptionally(e -> {
            System.out.println(e.getCause().getMessage());      // no such city
            return 0;
        }).join();
        System.out.println(fallback);                           // 0

        List<CompletableFuture<Integer>> all = new ArrayList<>();
        for (String city : List.of("Rome", "Oslo", "Madrid")) {
            all.add(temperature(city));                         // start them all before waiting for any
        }
        CompletableFuture.allOf(all.toArray(new CompletableFuture<?>[0])).join();
        System.out.println(all.stream().map(CompletableFuture::join).toList()); // [12, 12, 18]

        // Successes and failures collected separately, with a time limit and your own executor
        Map<String, Integer> results = new ConcurrentHashMap<>();
        Map<String, String> failures = new ConcurrentHashMap<>();
        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            CompletableFuture<?> ok = CompletableFuture.supplyAsync(() -> 42, executor)
                    .handle((value, error) -> record("ok", value, error, results, failures));
            CompletableFuture<?> slow = CompletableFuture.supplyAsync(() -> {
                        pause(300);
                        return 1;
                    }, executor)
                    .orTimeout(100, TimeUnit.MILLISECONDS)
                    .handle((value, error) -> record("slow", value, error, results, failures));
            CompletableFuture.allOf(ok, slow).join();           // never throws: handle dealt with the failures
        }
        System.out.println(results + " " + failures);           // {ok=42} {slow=TimeoutException}
    }

    private static Void record(String name, Integer value, Throwable error,
                               Map<String, Integer> results, Map<String, String> failures) {
        if (error == null) {
            results.put(name, value);
        } else {
            Throwable real = error instanceof CompletionException ? error.getCause() : error;
            failures.put(name, real.getClass().getSimpleName());
        }
        return null;
    }
}
