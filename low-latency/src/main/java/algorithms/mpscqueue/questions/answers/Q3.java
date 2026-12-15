package algorithms.mpscqueue.questions.answers;

import algorithms.mpscqueue.examples.MpscArrayQueue;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Q3: Claimed is not published: the consumer side.
 *
 * The fix for Q2's problem: every SLOT carries its own "published" signal. In MpscArrayQueue it's the
 * element itself: null = empty, non-null = published. (Other designs keep a per-slot sequence number,
 * like the Disruptor's availableBuffer, so that null can be a value.)
 * - Producer: claim with CAS, then SLOTS.setRelease(slot, element). The release makes the element's own
 *   fields visible before it appears in the slot.
 * - Consumer: look at slot (head & mask) with getAcquire. Non-null: take it, set the slot back to null
 *   (release), advance head (release: producers read it to check for space). Null: if head == tail, the
 *   queue is really empty; if head < tail, a producer has claimed but not yet written it, so spin briefly.
 * The consumer never reads ahead: it takes slots strictly in sequence order. So messages from ONE
 * producer arrive in the order it sent them; messages from different producers interleave in the order
 * they CLAIMED their sequences.
 *
 * The test: 4 producers each send 2,500,000 (producer, counter) messages. The consumer checks that the
 * total is right, and that each producer's counters arrive in increasing order.
 *
 * Remember:
 * - With several producers, tail means "claimed". Each slot needs its own published flag.
 * - The consumer takes slots in order and waits (briefly) for a claimed-but-unwritten one.
 * - Per-producer order is preserved; across producers, the order is the claim order.
 */
public final class Q3 {

    record Message(int producer, int counter) {
    }

    public static void main(String[] args) throws InterruptedException {
        int producers = 4;
        int perProducer = 2_500_000;
        MpscArrayQueue<Message> queue = new MpscArrayQueue<>(4_096);
        Message[][] messages = new Message[producers][perProducer];          // pre-created
        for (int p = 0; p < producers; p++) {
            for (int i = 0; i < perProducer; i++) {
                messages[p][i] = new Message(p, i);
            }
        }
        AtomicInteger done = new AtomicInteger();
        long[] stats = new long[2];                                         // received, out-of-order
        Thread consumer = new Thread(() -> {
            int[] lastSeen = new int[producers];
            java.util.Arrays.fill(lastSeen, -1);
            long received = 0;
            while (received < (long) producers * perProducer) {
                Message m = queue.poll();
                if (m == null) {
                    Thread.onSpinWait();
                    continue;
                }
                received++;
                if (m.counter() != lastSeen[m.producer()] + 1) {
                    stats[1]++;
                }
                lastSeen[m.producer()] = m.counter();
            }
            stats[0] = received;
        });
        consumer.start();
        long start = System.nanoTime();
        for (int p = 0; p < producers; p++) {
            Message[] mine = messages[p];
            Thread.ofPlatform().start(() -> {
                for (Message m : mine) {
                    while (!queue.offer(m)) {
                        Thread.onSpinWait();
                    }
                }
                done.incrementAndGet();
            });
        }
        consumer.join();
        double seconds = (System.nanoTime() - start) / 1e9;
        System.out.printf("received %,d of %,d, out of order per producer: %d, %.1f million/s%n",
                stats[0], (long) producers * perProducer, stats[1], stats[0] / seconds / 1e6);
        // received 10,000,000 of 10,000,000, out of order per producer: 0, ~9-14 million/s
    }
}
