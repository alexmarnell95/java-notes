package features.concurrency.examples;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * ScheduledExecutorService: run tasks after a delay, or repeatedly.
 */
public final class ScheduledExecutorExample {

    public static void main(String[] args) throws InterruptedException {
        try (ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor()) {
            scheduler.schedule(() -> System.out.println("once, after 100 ms"), 100, TimeUnit.MILLISECONDS);
            var ticker = scheduler.scheduleAtFixedRate(() -> System.out.println("tick"), 0, 60, TimeUnit.MILLISECONDS);
            Thread.sleep(200);
            ticker.cancel(false);                    // stop the repeating task
        }
    }
}
