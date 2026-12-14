package features.concurrency.examples;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Semaphore;

/**
 * Semaphore: at most N threads in a section at once.
 */
public final class SemaphoreExample {

    public static void main(String[] args) {
        Semaphore permits = new Semaphore(2);           // 2 at a time
        try (ExecutorService pool = Executors.newVirtualThreadPerTaskExecutor()) {
            for (int i = 1; i <= 5; i++) {
                int id = i;
                pool.submit(() -> {
                    permits.acquire();                  // waits for a free permit
                    try {
                        System.out.println("task " + id + " in (free permits: " + permits.availablePermits() + ")");
                        Thread.sleep(50);
                    } finally {
                        permits.release();              // always give it back
                    }
                    return null;
                });
            }
        }
    }
}
