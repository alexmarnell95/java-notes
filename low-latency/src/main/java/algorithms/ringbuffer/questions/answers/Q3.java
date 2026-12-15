package algorithms.ringbuffer.questions.answers;

import algorithms.ringbuffer.examples.SpscRingBuffer;

/**
 * Q3: Padding and cached sequences.
 *
 * Q2's ring has two kinds of cache-line traffic per element:
 * - FALSE SHARING: head and tail are next to each other in one line, so every write by either thread
 *   invalidates the line for the other (falsesharing Q1).
 * - TRUE SHARING: offer() reads head and poll() reads tail on EVERY call, pulling the line the other
 *   core has just written.
 * Fixes (falsesharing Q6):
 * - PAD head and tail onto separate cache lines (class-hierarchy padding).
 * - CACHE the other side's sequence in a plain field owned by this side. The producer re-reads head only
 *   when its cached copy says the ring is full; the consumer re-reads tail only when its copy says
 *   empty. When the ring is half full, a single re-read covers hundreds of elements.
 *
 * The finished version is examples/SpscRingBuffer (generic, with drain() from Q4). Here it's compared
 * with Q2's version, both passing 50 million values (as Long objects in SpscRingBuffer, but they're
 * pre-created so that allocation isn't what's measured).
 *
 * Remember:
 * - Pad the producer's and consumer's fields onto separate cache lines.
 * - Cache the other side's sequence; re-read it only when full (producer) or empty (consumer).
 * - Together, these typically make an SPSC queue 2-3 times faster.
 */
public final class Q3 {

    static final int COUNT = 50_000_000;
    static final Long[] VALUES = new Long[1_024];

    static {
        for (int i = 0; i < VALUES.length; i++) {
            VALUES[i] = (long) i;
        }
    }

    static double q2Ring() throws InterruptedException {
        Q2.ConcurrentLongRing ring = new Q2.ConcurrentLongRing(1_024);
        Thread consumer = new Thread(() -> {
            long[] out = new long[1];
            for (int received = 0; received < COUNT; ) {
                if (ring.poll(out)) {
                    received++;
                } else {
                    Thread.onSpinWait();
                }
            }
        });
        long start = System.nanoTime();
        consumer.start();
        for (int i = 0; i < COUNT; i++) {
            while (!ring.offer(i)) {
                Thread.onSpinWait();
            }
        }
        consumer.join();
        return COUNT / ((System.nanoTime() - start) / 1e9) / 1e6;
    }

    static double paddedCachedRing() throws InterruptedException {
        SpscRingBuffer<Long> ring = new SpscRingBuffer<>(1_024);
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
        for (int i = 0; i < COUNT; i++) {
            while (!ring.offer(VALUES[i & 1_023])) {
                Thread.onSpinWait();
            }
        }
        consumer.join();
        return COUNT / ((System.nanoTime() - start) / 1e9) / 1e6;
    }

    public static void main(String[] args) throws InterruptedException {
        for (int round = 1; round <= 3; round++) {
            System.out.printf("round %d: Q2's ring %5.1f M/s   padded + cached %6.1f M/s%n", round, q2Ring(), paddedCachedRing());
        }
        // round 1: Q2's ring  52.8 M/s   padded + cached  140.8 M/s
        // round 2: Q2's ring  45.0 M/s   padded + cached  166.4 M/s
        // round 3: Q2's ring  51.6 M/s   padded + cached  115.4 M/s   (2-3 times faster)
    }
}
