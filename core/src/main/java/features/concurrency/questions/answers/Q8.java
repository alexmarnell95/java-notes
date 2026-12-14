package features.concurrency.questions.answers;

import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * Q8: CompletableFuture.
 *
 * A CompletableFuture is a Future you can CHAIN: describe what happens next, without blocking.
 *   supplyAsync(supplier)     start a task that returns a value
 *   thenApply(f)              transform the result               (like map)
 *   thenCompose(f)            chain another async step           (like flatMap)
 *   thenCombine(other, f)     combine with a second future when both finish
 *   exceptionally(f)          recover from a failure with a fallback value
 *   handle((value, ex) -> ..) deal with success or failure in one place
 *   allOf(...) / anyOf(...)   wait for all of them / the first one
 *
 * Remember:
 * - Without an executor argument, the *Async methods use the common ForkJoinPool. For blocking I/O,
 *   pass your own executor (e.g. virtual threads).
 * - join() is like get(), but throws an unchecked CompletionException. Only call it at the very end.
 * - An exception skips the following thenApply steps until something handles it (exceptionally or handle).
 * - Timeouts: orTimeout(duration) fails the future; completeOnTimeout(value, duration) uses a default instead.
 */
public final class Q8 {

    static CompletableFuture<Double> fetchPrice(String product) {
        return CompletableFuture.supplyAsync(() -> {
            sleep(100);
            if (product.equals("unknown")) {
                throw new IllegalArgumentException("no such product: " + product);
            }
            return 19.99;
        });
    }

    static CompletableFuture<Double> fetchRate(String currency) {
        return CompletableFuture.supplyAsync(() -> {
            sleep(150);
            return currency.equals("EUR") ? 1.17 : 1.0;
        });
    }

    static void sleep(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public static void main(String[] args) {
        long start = System.nanoTime();
        CompletableFuture<String> priceInEuros = fetchPrice("book")
                .thenCombine(fetchRate("EUR"), (price, rate) -> price * rate)  // both run in parallel
                .thenApply(eur -> String.format("EUR %.2f", eur));
        System.out.println(priceInEuros.join() + " in ~" + (System.nanoTime() - start) / 1_000_000 + " ms (not 250)");

        String recovered = fetchPrice("unknown")
                .thenApply(p -> "price " + p)                                  // skipped: the fetch failed
                .exceptionally(ex -> "fallback: " + ex.getCause().getMessage())
                .join();
        System.out.println(recovered);

        List<CompletableFuture<Double>> rates = List.of(fetchRate("EUR"), fetchRate("USD"), fetchRate("GBP"));
        CompletableFuture.allOf(rates.toArray(new CompletableFuture<?>[0])).join();
        System.out.println("all rates: " + rates.stream().map(CompletableFuture::join).toList());
    }
}
