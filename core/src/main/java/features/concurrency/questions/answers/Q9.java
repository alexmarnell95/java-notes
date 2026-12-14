package features.concurrency.questions.answers;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Q9: ScheduledExecutorService.
 *
 * scheduleAtFixedRate(task, initialDelay, period)    : starts are `period` apart, measured start to start.
 *   If a run takes longer than the period, the next one starts as soon as it finishes. Runs never overlap.
 * scheduleWithFixedDelay(task, initialDelay, delay)  : waits `delay` AFTER each run ENDS before starting
 *   the next.
 *
 * Remember:
 * - If a periodic task THROWS, it silently stops being scheduled. Catch exceptions inside periodic tasks.
 * - Cancel a periodic task through the ScheduledFuture it returns (cancel(false)), or shut the executor down.
 * - Use it instead of java.util.Timer, which runs everything on one thread and dies if one task throws.
 */
public final class Q9 {

    public static void main(String[] args) throws InterruptedException {
        try (ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1)) {
            scheduler.schedule(() -> System.out.println("one-off task after 50 ms"), 50, TimeUnit.MILLISECONDS);

            AtomicInteger beats = new AtomicInteger();
            ScheduledFuture<?> heartbeat = scheduler.scheduleAtFixedRate(
                    () -> System.out.println("heartbeat " + beats.incrementAndGet()),
                    0, 100, TimeUnit.MILLISECONDS);

            Thread.sleep(520);
            heartbeat.cancel(false);
            System.out.println("heartbeat stopped after " + beats.get() + " beats");
        }
    }
}
