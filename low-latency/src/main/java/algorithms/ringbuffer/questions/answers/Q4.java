package algorithms.ringbuffer.questions.answers;

import algorithms.ringbuffer.examples.SpscRingBuffer;

/**
 * Q4: Batching: draining everything available.
 *
 * poll() takes one element at a time. drain(handler) reads the tail ONCE, hands EVERY available element
 * to the handler, and publishes head ONCE at the end.
 *
 * On the ring's own bookkeeping, that saves little here: thanks to Q3's cached sequences, poll() is
 * already cheap, and when the consumer is faster than the producer, batches are tiny anyway. The big win
 * is batching the consumer's EXPENSIVE work: anything with a fixed cost per call, like writing to a
 * socket or file, flushing, committing, or sending an acknowledgement. Here each "flush" costs ~0.5 us:
 * - poll() style: handle one element, flush, repeat. The consumer can't keep up: ~1.7 million/s.
 * - drain() style: handle everything available, then flush ONCE.
 * And batching is self-adjusting: when the consumer falls behind, more elements are waiting, so batches
 * grow and the per-element cost of the flush shrinks, until it catches up. That's why the Disruptor has
 * endOfBatch (disruptor Q2), and why Aeron polls up to a fragment limit.
 *
 * The cost: the producer can't reuse slots until the whole batch is processed, so keep the handler
 * quick, or cap the batch size.
 *
 * Remember:
 * - drain(): read the tail once, process everything, publish the head once.
 * - The real win is doing the consumer's per-call work (flush, syscall, ack) once per BATCH.
 * - Batches grow under load, so batching consumers catch up instead of falling further behind.
 */
public final class Q4 {

    static final int COUNT = 5_000_000;
    static long sink;

    /** Stands in for a fixed per-call cost such as a write() system call or a flush: ~0.5 us. */
    static void flush() {
        for (int i = 0; i < 2_000; i++) {
            sink += i;
        }
    }

    static double run(boolean batch, long[] batches) throws InterruptedException {
        SpscRingBuffer<Long> ring = new SpscRingBuffer<>(1_024);
        long[] received = new long[1];
        Thread consumer = new Thread(() -> {
            while (received[0] < COUNT) {
                int got;
                if (batch) {
                    got = ring.drain(value -> received[0]++);
                    if (got > 0) {
                        flush();                                   // once per batch
                        batches[0]++;
                    }
                } else {
                    got = ring.poll() != null ? 1 : 0;
                    if (got > 0) {
                        received[0]++;
                        flush();                                   // once per element
                    }
                }
                if (got == 0) {
                    Thread.onSpinWait();
                }
            }
        });
        long start = System.nanoTime();
        consumer.start();
        for (int i = 0; i < COUNT; i++) {
            while (!ring.offer(Q3.VALUES[i & 1_023])) {
                Thread.onSpinWait();
            }
        }
        consumer.join();
        return COUNT / ((System.nanoTime() - start) / 1e9) / 1e6;
    }

    public static void main(String[] args) throws InterruptedException {
        for (int round = 1; round <= 2; round++) {
            long[] batches = new long[1];
            double one = run(false, batches);
            double drained = run(true, batches);
            System.out.printf("round %d: poll() + flush each %5.2f M/s   drain() + flush per batch %6.1f M/s (average batch %.0f)%n",
                    round, one, drained, COUNT / (double) batches[0]);
        }
        // round 1: poll() + flush each  1.80 M/s   drain() + flush per batch  167.8 M/s (average batch 486)
        // round 2: poll() + flush each  1.69 M/s   drain() + flush per batch  315.4 M/s (average batch 370)
        // 100 times faster: the flush cost is shared by hundreds of elements
    }
}
