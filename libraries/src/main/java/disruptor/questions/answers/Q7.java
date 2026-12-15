package disruptor.questions.answers;

import com.lmax.disruptor.RingBuffer;
import com.lmax.disruptor.YieldingWaitStrategy;
import com.lmax.disruptor.dsl.Disruptor;
import com.lmax.disruptor.dsl.ProducerType;
import com.lmax.disruptor.util.DaemonThreadFactory;
import java.lang.management.ManagementFactory;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;

/**
 * Q7: Putting it together: Disruptor vs ArrayBlockingQueue.
 *
 * Where the Disruptor's advantage comes from:
 * - NO GARBAGE: the queue needs an object per item (here a boxed Long, 16 bytes), plus lock-queue nodes
 *   whenever a thread has to wait. 10 million items = about 250 MB of garbage. The Disruptor writes into
 *   preallocated events: 0 bytes.
 * - NO LOCKS: ArrayBlockingQueue uses ONE lock for both put and take, so producer and consumer fight
 *   over it, and blocking/waking threads costs microseconds. The Disruptor's single producer and single
 *   consumer each write only their own sequence.
 * - BATCHING: the consumer takes everything available in one go (Q2), reading the producer's sequence
 *   once per batch rather than once per item.
 * - NO FALSE SHARING: the Disruptor pads its sequences onto separate cache lines (low-latency/falsesharing).
 *
 * Here the Disruptor was about 8 times faster, with zero allocation. The gap is bigger with
 * more contention, and smaller if each item takes real work to process. Measure with your workload.
 *
 * Remember:
 * - The wins come from preallocation, single writers, batching and cache-friendly layout.
 *   The same ideas apply without the library (low-latency/ringbuffer).
 * - For ordinary apps, a BlockingQueue is simpler and fast enough. Reach for the Disruptor when
 *   profiling shows the hand-off between threads matters.
 */
public final class Q7 {

    static final long COUNT = 10_000_000;

    static final class LongEvent {
        long value;
    }

    static long allocatedBytes() {
        return ((com.sun.management.ThreadMXBean) ManagementFactory.getThreadMXBean()).getCurrentThreadAllocatedBytes();
    }

    static void blockingQueue() throws InterruptedException {
        BlockingQueue<Long> queue = new ArrayBlockingQueue<>(65_536);
        long[] sum = new long[1];
        Thread consumer = Thread.ofPlatform().start(() -> {
            try {
                for (long i = 0; i < COUNT; i++) {
                    sum[0] += queue.take();
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });
        long allocatedBefore = allocatedBytes();
        long start = System.nanoTime();
        for (long i = 0; i < COUNT; i++) {
            queue.put(i);                                       // boxes every value above 127
        }
        consumer.join();
        report("ArrayBlockingQueue<Long>", start, allocatedBefore, sum[0]);
    }

    static void disruptor() {
        Disruptor<LongEvent> disruptor = new Disruptor<>(LongEvent::new, 65_536, DaemonThreadFactory.INSTANCE,
                ProducerType.SINGLE, new YieldingWaitStrategy());
        long[] sum = new long[1];
        disruptor.handleEventsWith((event, sequence, endOfBatch) -> sum[0] += event.value);
        RingBuffer<LongEvent> ring = disruptor.start();
        long allocatedBefore = allocatedBytes();
        long start = System.nanoTime();
        for (long i = 0; i < COUNT; i++) {
            long sequence = ring.next();
            ring.get(sequence).value = i;
            ring.publish(sequence);
        }
        disruptor.shutdown();
        report("Disruptor", start, allocatedBefore, sum[0]);
    }

    static void report(String name, long start, long allocatedBefore, long sum) {
        long millis = (System.nanoTime() - start) / 1_000_000;
        long allocated = allocatedBytes() - allocatedBefore;
        System.out.printf("%-26s %,6d ms  %,8.1f million/s  producer allocated %,13d bytes  sum ok? %b%n",
                name, millis, COUNT / 1_000.0 / Math.max(1, millis), allocated, sum == COUNT * (COUNT - 1) / 2);
    }

    public static void main(String[] args) throws InterruptedException {
        System.out.println("warm-up:");
        blockingQueue();
        disruptor();
        System.out.println("measured:");
        blockingQueue();
        disruptor();
        // ArrayBlockingQueue<Long>  ~ 850 ms   ~ 12 million/s    producer allocated ~ 250,000,000 bytes
        // Disruptor                 ~ 100 ms   ~ 100 million/s   producer allocated ~ 0 bytes (a few hundred of noise)
    }
}
