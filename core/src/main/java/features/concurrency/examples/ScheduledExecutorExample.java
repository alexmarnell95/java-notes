package features.concurrency.examples;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * ScheduledExecutorService: run tasks after a delay, or repeatedly.
 *
 *   scheduleAtFixedRate     every N ms from START to start. A slow run makes the next one late, but two
 *                           never overlap
 *   scheduleWithFixedDelay  waits N ms from the END of one run to the start of the next
 *
 * If a repeating task throws, it silently stops repeating: catch exceptions inside it.
 */
public final class ScheduledExecutorExample {

    public static void main(String[] args) throws InterruptedException {
        AtomicInteger ticks = new AtomicInteger();
        try (ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor()) {
            scheduler.schedule(() -> System.out.println("once, after 30 ms"), 30, TimeUnit.MILLISECONDS);

            ScheduledFuture<?> ticker = scheduler.scheduleAtFixedRate(
                    ticks::incrementAndGet, 0, 40, TimeUnit.MILLISECONDS); // first delay, then the gap
            Thread.sleep(200);
            ticker.cancel(false);                    // stop the repeating task (false: don't interrupt a running one)
        }
        System.out.println("ticked several times: " + (ticks.get() >= 3)); // ticked several times: true
    }
}
