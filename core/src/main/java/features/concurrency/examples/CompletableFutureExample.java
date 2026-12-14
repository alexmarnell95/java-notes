package features.concurrency.examples;

import java.util.concurrent.CompletableFuture;

/**
 * CompletableFuture: chain async steps, combine results and handle errors without blocking in between.
 */
public final class CompletableFutureExample {

    public static void main(String[] args) {
        CompletableFuture<Integer> a = CompletableFuture.supplyAsync(() -> 20);
        CompletableFuture<Integer> b = CompletableFuture.supplyAsync(() -> 22);

        String result = a.thenCombine(b, Integer::sum)        // run both, combine
                .thenApply(sum -> "sum is " + sum)            // transform
                .join();                                      // wait at the very end
        System.out.println(result);

        String safe = CompletableFuture.<String>supplyAsync(() -> {
                    throw new IllegalStateException("down");
                })
                .exceptionally(ex -> "fallback")              // recover
                .join();
        System.out.println(safe);
    }
}
