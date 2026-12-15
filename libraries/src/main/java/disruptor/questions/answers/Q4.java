package disruptor.questions.answers;

import com.lmax.disruptor.BlockingWaitStrategy;
import com.lmax.disruptor.BusySpinWaitStrategy;
import com.lmax.disruptor.RingBuffer;
import com.lmax.disruptor.SleepingWaitStrategy;
import com.lmax.disruptor.WaitStrategy;
import com.lmax.disruptor.YieldingWaitStrategy;
import com.lmax.disruptor.dsl.Disruptor;
import com.lmax.disruptor.dsl.ProducerType;
import com.lmax.disruptor.util.DaemonThreadFactory;
import java.util.Arrays;

/**
 * Q4: Wait strategies.
 *
 * A WAIT STRATEGY is how a handler waits when there are no new events (like Agrona's idle strategies):
 *   BlockingWaitStrategy   a lock and condition variable. The handler SLEEPS, and the producer must wake
 *                          it. Uses no CPU when idle, but waking a thread costs tens of microseconds.
 *                          The default.
 *   SleepingWaitStrategy   spins, then yields, then parks for a short time. Low CPU, and the producer
 *                          never has to signal anyone. Good for background work such as logging,
 *                          where a little delay doesn't matter.
 *   YieldingWaitStrategy   spins, then Thread.yield(). Low latency, ~100% CPU, but polite to other threads.
 *   BusySpinWaitStrategy   spins all the time. Lowest latency, burns a whole core even when idle. Only with
 *                          a dedicated core (more cores than busy threads, ideally pinned).
 *
 * The demo publishes one event after the handler has been idle for 10 ms, and measures how long the
 * handler takes to see it.
 *
 * Remember:
 * - The trade-off: lower latency costs more CPU while idle.
 * - Blocking (default, CPU-friendly) < Sleeping < Yielding < BusySpin (fastest, needs a spare core).
 * - Never use more busy-spinning threads than you have physical cores. Spinners fighting over a core
 *   are far worse than blocking.
 */
public final class Q4 {

    static final class PingEvent {
        long sentAt;
    }

    static volatile long lastDelay = -1;

    static long roundTrip(RingBuffer<PingEvent> ring) {
        lastDelay = -1;
        long sequence = ring.next();
        ring.get(sequence).sentAt = System.nanoTime();
        ring.publish(sequence);
        while (lastDelay < 0) {
            Thread.onSpinWait();
        }
        return lastDelay;
    }

    static long medianDelayNanos(WaitStrategy waitStrategy) throws InterruptedException {
        Disruptor<PingEvent> disruptor = new Disruptor<>(PingEvent::new, 1_024, DaemonThreadFactory.INSTANCE,
                ProducerType.SINGLE, waitStrategy);
        disruptor.handleEventsWith((event, sequence, endOfBatch) -> lastDelay = System.nanoTime() - event.sentAt);
        RingBuffer<PingEvent> ring = disruptor.start();

        for (int i = 0; i < 20_000; i++) {
            roundTrip(ring);                                  // warm-up
        }
        long[] delays = new long[21];
        for (int i = 0; i < delays.length; i++) {
            Thread.sleep(10);                                 // let the handler go idle
            delays[i] = roundTrip(ring);
        }
        disruptor.shutdown();
        Arrays.sort(delays);
        return delays[delays.length / 2];
    }

    public static void main(String[] args) throws InterruptedException {
        WaitStrategy[] strategies = {
                new BlockingWaitStrategy(), new SleepingWaitStrategy(), new YieldingWaitStrategy(), new BusySpinWaitStrategy()
        };
        for (WaitStrategy strategy : strategies) {
            System.out.printf("%-22s median delay %,10d ns%n", strategy.getClass().getSimpleName(), medianDelayNanos(strategy));
        }
        // BlockingWaitStrategy   ~ 30,000-50,000 ns    (waking a sleeping thread)
        // SleepingWaitStrategy   ~ 15,000,000 ns on Windows (its short park lasts a whole 15.6 ms timer tick,
        //                        see Agrona Q6); ~ 100,000 ns or less on Linux
        // YieldingWaitStrategy   ~ 2,000 ns
        // BusySpinWaitStrategy   ~ 1,000-7,000 ns       (noisy on a desktop: the OS moves threads around)
    }
}
