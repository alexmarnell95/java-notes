package disruptor.questions.answers;

import com.lmax.disruptor.RingBuffer;
import com.lmax.disruptor.YieldingWaitStrategy;
import com.lmax.disruptor.dsl.Disruptor;
import com.lmax.disruptor.dsl.ProducerType;
import com.lmax.disruptor.util.DaemonThreadFactory;
import java.util.ArrayList;
import java.util.List;

/**
 * Q5: Single and multiple producers.
 *
 * ProducerType.SINGLE: only ONE thread ever publishes. Claiming the next sequence is just "next++" on a
 * plain field, with no atomic operations. That's the fastest option.
 * ProducerType.MULTI: any number of threads publish. Claiming a sequence uses an atomic
 * compare-and-swap, and an extra "available" array tracks which claimed slots have been published,
 * since threads can publish out of order. Safe, but slower.
 *
 * Declaring SINGLE and publishing from several threads is a SILENT BUG: two threads can claim the same
 * sequence and overwrite each other's events, so events are lost or duplicated. Nothing checks it.
 *
 * Better than MULTI, if you can: give each producer its own SINGLE ring buffer, or funnel producers
 * into one thread, so every piece of state has a single writer (the single-writer principle).
 *
 * Remember:
 * - SINGLE is faster, but only correct with exactly one publishing thread. MULTI is the safe choice.
 * - The Disruptor(factory, size, threadFactory) constructor defaults to MULTI with BlockingWaitStrategy.
 */
public final class Q5 {

    static final class ValueEvent {
        long value;
    }

    static long[] sumWithHandler(Disruptor<ValueEvent> disruptor) {
        long[] result = new long[2];                          // [count, sum]
        disruptor.handleEventsWith((event, sequence, endOfBatch) -> {
            result[0]++;
            result[1] += event.value;
        });
        return result;
    }

    static void publish(RingBuffer<ValueEvent> ring, long count) {
        for (long i = 1; i <= count; i++) {
            long sequence = ring.next();
            ring.get(sequence).value = i;
            ring.publish(sequence);
        }
    }

    static long singleThreadMillis(ProducerType type, long count) {
        Disruptor<ValueEvent> disruptor = new Disruptor<>(ValueEvent::new, 65_536, DaemonThreadFactory.INSTANCE, type, new YieldingWaitStrategy());
        sumWithHandler(disruptor);
        RingBuffer<ValueEvent> ring = disruptor.start();
        long start = System.nanoTime();
        publish(ring, count);
        disruptor.shutdown();
        return (System.nanoTime() - start) / 1_000_000;
    }

    public static void main(String[] args) throws InterruptedException {
        Disruptor<ValueEvent> multi = new Disruptor<>(ValueEvent::new, 1_024, DaemonThreadFactory.INSTANCE,
                ProducerType.MULTI, new YieldingWaitStrategy());
        long[] result = sumWithHandler(multi);
        RingBuffer<ValueEvent> ring = multi.start();

        long perProducer = 1_000_000;
        List<Thread> producers = new ArrayList<>();
        for (int p = 0; p < 3; p++) {
            producers.add(Thread.ofPlatform().start(() -> publish(ring, perProducer)));
        }
        for (Thread producer : producers) {
            producer.join();
        }
        multi.shutdown();
        long expectedSum = 3 * (perProducer * (perProducer + 1) / 2);
        System.out.printf("MULTI, 3 producers: %,d events, sum correct? %b%n", result[0], result[1] == expectedSum);
        // MULTI, 3 producers: 3,000,000 events, sum correct? true

        long count = 20_000_000;
        singleThreadMillis(ProducerType.SINGLE, 2_000_000);   // warm-up
        singleThreadMillis(ProducerType.MULTI, 2_000_000);
        System.out.printf("1 producer thread, %,d events: SINGLE %,d ms, MULTI %,d ms%n", count,
                singleThreadMillis(ProducerType.SINGLE, count), singleThreadMillis(ProducerType.MULTI, count));
        // SINGLE ~ 480 ms, MULTI ~ 1,080 ms: about twice as fast without a compare-and-swap per event
    }
}
