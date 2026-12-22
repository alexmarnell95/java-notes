package features.concurrency.examples;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Semaphore;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Semaphore: at most N threads in a section at once. acquire() takes a permit (waiting if there are none), and
 * release() gives it back: always in finally.
 */
public final class SemaphoreExample {

    public static void main(String[] args) {
        Semaphore permits = new Semaphore(3);           // 3 at a time
        AtomicInteger inside = new AtomicInteger();
        AtomicInteger mostInside = new AtomicInteger();
        try (ExecutorService pool = Executors.newVirtualThreadPerTaskExecutor()) {
            for (int i = 1; i <= 9; i++) {
                pool.submit(() -> {
                    permits.acquire();                  // waits for a free permit
                    try {
                        int now = inside.incrementAndGet();
                        mostInside.accumulateAndGet(now, Math::max); // remember the highest, to prove the limit
                        Thread.sleep(20);
                        inside.decrementAndGet();
                    } finally {
                        permits.release();              // always give it back
                    }
                    return null;
                });
            }
        }
        System.out.println("most at once: " + mostInside.get()); // most at once: 3
    }
}
