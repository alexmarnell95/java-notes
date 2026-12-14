package features.concurrency.questions.answers;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Semaphore;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Q10: Putting it together: a rate-limited fetcher.
 *
 * Virtual threads make each fetch a simple blocking call. The Semaphore caps how many run at once. The
 * CompletableFuture handles timeouts and failures, and the ConcurrentHashMap collects results from
 * every thread safely.
 *
 * Remember:
 * - Limit concurrency with a Semaphore (Q7), not by shrinking the thread pool, especially with virtual threads.
 * - Every remote call needs a timeout. orTimeout fails the future, but it does NOT stop the underlying
 *   work: the task keeps running unless you also cancel or interrupt it.
 * - Collect results into concurrent structures, or better, return them from the futures and combine
 *   them at the end.
 */
public final class Q10 {

    private static final Semaphore PERMITS = new Semaphore(3);
    private static final AtomicInteger ACTIVE = new AtomicInteger();
    private static final AtomicInteger MAX_ACTIVE = new AtomicInteger();

    static String fetch(String url) throws InterruptedException {
        PERMITS.acquire();
        try {
            MAX_ACTIVE.accumulateAndGet(ACTIVE.incrementAndGet(), Math::max);
            Thread.sleep(url.contains("slow") ? 2_000 : ThreadLocalRandom.current().nextInt(50, 150));
            if (url.contains("broken")) {
                throw new IllegalStateException("HTTP 500 from " + url);
            }
            return "<html>" + url + "</html>";
        } finally {
            ACTIVE.decrementAndGet();
            PERMITS.release();
        }
    }

    public static void main(String[] args) {
        List<String> urls = new ArrayList<>();
        for (int i = 1; i <= 8; i++) {
            urls.add("https://example.com/page" + i);
        }
        urls.add("https://example.com/broken");
        urls.add("https://example.com/slow");

        Map<String, String> pages = new ConcurrentHashMap<>();
        Map<String, String> failures = new ConcurrentHashMap<>();

        try (ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()) {
            List<CompletableFuture<Void>> futures = new ArrayList<>();
            for (String url : urls) {
                futures.add(CompletableFuture.supplyAsync(() -> {
                            try {
                                return fetch(url);
                            } catch (InterruptedException e) {
                                Thread.currentThread().interrupt();
                                throw new IllegalStateException("interrupted", e);
                            }
                        }, executor)
                        .orTimeout(500, TimeUnit.MILLISECONDS)
                        .handle((page, ex) -> {
                            if (ex == null) {
                                pages.put(url, page);
                            } else {
                                failures.put(url, ex.getClass().getSimpleName()
                                        + (ex.getCause() != null ? ": " + ex.getCause().getMessage() : ""));
                            }
                            return null;
                        }));
            }
            CompletableFuture.allOf(futures.toArray(new CompletableFuture<?>[0])).join();
            executor.shutdownNow(); // stop the "slow" fetch that's still sleeping
        }

        System.out.println("fetched " + pages.size() + " pages, max concurrent = " + MAX_ACTIVE.get());
        failures.forEach((url, reason) -> System.out.println("failed " + url + " -> " + reason));
    }
}
