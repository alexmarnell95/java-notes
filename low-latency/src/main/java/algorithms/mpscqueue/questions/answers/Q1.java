package algorithms.mpscqueue.questions.answers;

import algorithms.ringbuffer.examples.SpscRingBuffer;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Q1: Why the SPSC ring breaks with two producers.
 *
 * SpscRingBuffer.offer() does: read tail (plain), write buffer[tail & mask], setRelease(tail + 1).
 * With TWO producers running offer() at the same time:
 *   Producer A reads tail = 7.         Producer B reads tail = 7.
 *   A writes its value into slot 7.    B writes ITS value into slot 7 (A's value is overwritten: LOST).
 *   A sets tail = 8.                   B sets tail = 8 (one slot published, two offers "succeeded").
 * With other timings a value can even be read twice, or the consumer can see tail go backwards. Either
 * way the single-writer assumption is broken, and so is the queue: silently, with no exception.
 *
 * The test: two producers each offer 5,000,000 distinct values; the consumer counts what arrives. Both
 * producers' offer() calls return true every time, yet values go missing.
 *
 * Remember:
 * - SPSC code assumes ONE writer per sequence. Break that and it corrupts silently.
 * - Several producers need an ATOMIC claim of the slot (Q2).
 * - Name/document single-threaded-only methods loudly: nothing stops a caller misusing them.
 */
public final class Q1 {

    public static void main(String[] args) throws InterruptedException {
        int perProducer = 5_000_000;
        SpscRingBuffer<Integer> ring = new SpscRingBuffer<>(1_024);
        AtomicInteger producersDone = new AtomicInteger();
        boolean[] seen = new boolean[2 * perProducer];
        long[] counts = new long[2];                                  // received, duplicates
        Thread consumer = new Thread(() -> {
            while (producersDone.get() < 2 || ring.size() > 0) {
                Integer value = ring.poll();
                if (value == null) {
                    Thread.onSpinWait();
                    continue;
                }
                counts[0]++;
                if (seen[value]) {
                    counts[1]++;
                }
                seen[value] = true;
            }
        });
        consumer.start();
        Integer[] values = new Integer[2 * perProducer];
        for (int i = 0; i < values.length; i++) {
            values[i] = i;
        }
        Thread[] producers = new Thread[2];
        for (int p = 0; p < 2; p++) {
            int first = p * perProducer;
            producers[p] = Thread.ofPlatform().start(() -> {
                for (int i = first; i < first + perProducer; i++) {
                    while (!ring.offer(values[i])) {                  // WRONG: two threads calling offer()
                        Thread.onSpinWait();
                    }
                }
                producersDone.incrementAndGet();
            });
        }
        for (Thread producer : producers) {
            producer.join();
        }
        consumer.join(5_000);
        long missing = 0;
        for (boolean s : seen) {
            if (!s) {
                missing++;
            }
        }
        System.out.printf("offered %,d (every offer returned true), received %,d, missing %,d, duplicates %,d%n",
                2L * perProducer, counts[0], missing, counts[1]);
        // offered 10,000,000 (every offer returned true), received 5,159,637, missing 4,840,363, duplicates 0
        // (nearly HALF the values silently lost; the exact numbers change every run)
    }
}
