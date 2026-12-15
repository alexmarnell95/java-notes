package algorithms.ringbuffer.questions.answers;

import algorithms.ringbuffer.examples.SpscRingBuffer;
import java.util.Queue;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ConcurrentLinkedQueue;
import support.Jvm;

/**
 * Q5: Putting it together: against ArrayBlockingQueue.
 *
 * The final generic ring (examples/SpscRingBuffer) against the JDK's general-purpose queues, all used
 * with non-blocking offer/poll and spinning, one producer and one consumer, 20 million pre-created Longs.
 * - ArrayBlockingQueue: an array ring too, but every offer and poll takes the SAME ReentrantLock (a CAS
 *   and a release each time, and the two threads fight over the lock's cache line), and it signals
 *   conditions. Safe for any number of producers and consumers. Allocates nothing per element.
 * - ConcurrentLinkedQueue: lock-free, unbounded, any number of threads, but allocates a 24-byte Node per
 *   element (garbage, cache misses).
 * - SpscRingBuffer: no locks, no CAS, no allocation, padded, cached sequences. Only correct for ONE
 *   producer and ONE consumer.
 * This is why low-latency systems pick the most SPECIFIC structure that fits: if you know there's one
 * producer and one consumer, an SPSC queue is many times faster than a general one. (JCTools has
 * production-quality SPSC/MPSC/MPMC queues; Agrona has OneToOneConcurrentArrayQueue.)
 *
 * Remember:
 * - General-purpose queues pay for generality: locks (ABQ) or allocation (CLQ).
 * - SPSC ring buffers: no locks, no CAS, no garbage. Several times faster.
 * - Use JCTools or Agrona in production, rather than your own.
 */
public final class Q5 {

    static final int COUNT = 20_000_000;

    interface Ring {
        boolean offer(Long value);

        Long poll();
    }

    static String run(String name, Ring ring) throws InterruptedException {
        Thread consumer = new Thread(() -> {
            for (int received = 0; received < COUNT; ) {
                if (ring.poll() != null) {
                    received++;
                } else {
                    Thread.onSpinWait();
                }
            }
        });
        long start = System.nanoTime();
        consumer.start();
        long allocatedBefore = Jvm.allocatedBytes();
        for (int i = 0; i < COUNT; i++) {
            while (!ring.offer(Q3.VALUES[i & 1_023])) {
                Thread.onSpinWait();
            }
        }
        long producerBytes = Jvm.allocatedBytes() - allocatedBefore;
        consumer.join();
        double rate = COUNT / ((System.nanoTime() - start) / 1e9) / 1e6;
        return String.format("%-22s %6.1f million/s   producer allocated %,6.1f bytes per element", name, rate, producerBytes / (double) COUNT);
    }

    static Ring of(Queue<Long> queue) {
        return new Ring() {
            public boolean offer(Long value) {
                return queue.offer(value);
            }

            public Long poll() {
                return queue.poll();
            }
        };
    }

    public static void main(String[] args) throws InterruptedException {
        for (int round = 1; round <= 2; round++) {
            System.out.println("round " + round);
            System.out.println("  " + run("ArrayBlockingQueue", of(new ArrayBlockingQueue<>(1_024))));
            System.out.println("  " + run("ConcurrentLinkedQueue", of(new ConcurrentLinkedQueue<>())));
            SpscRingBuffer<Long> spsc = new SpscRingBuffer<>(1_024);
            System.out.println("  " + run("SpscRingBuffer", new Ring() {
                public boolean offer(Long value) {
                    return spsc.offer(value);
                }

                public Long poll() {
                    return spsc.poll();
                }
            }));
        }
        // ArrayBlockingQueue       11.7 million/s   producer allocated    1.0 bytes per element  (lock-queue nodes when contended)
        // ConcurrentLinkedQueue    13.9 million/s   producer allocated   24.0 bytes per element  (a Node each)
        // SpscRingBuffer          104-160 million/s producer allocated    0.0 bytes per element  (~10 times faster)
    }
}
