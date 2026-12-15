package agrona.questions.answers;

import org.agrona.concurrent.ManyToOneConcurrentArrayQueue;
import org.agrona.concurrent.OneToOneConcurrentArrayQueue;
import support.JvmFlags;

/**
 * Q4: Concurrent queues between threads.
 *
 * Agrona's queues are BOUNDED, LOCK-FREE arrays named after how many threads may use each end:
 *   OneToOneConcurrentArrayQueue    exactly 1 producer thread, 1 consumer thread (SPSC)
 *   ManyToOneConcurrentArrayQueue   any number of producers, 1 consumer (MPSC)
 *   ManyToManyConcurrentArrayQueue  any number of each
 * The fewer threads allowed, the less coordination is needed, and the faster it is. SPSC needs only
 * ordered writes, no compare-and-swap at all. But the rule is NOT checked: two producers on a
 * OneToOne queue silently corrupt it. (See low-latency/mpscqueue for how they work inside.)
 *
 * They NEVER BLOCK:
 * - offer() returns false when the queue is full. The producer decides: retry, drop, or slow down (back pressure).
 * - poll() returns null when empty. The consumer decides how to wait (an idle strategy, Q6).
 * drain(handler, limit) takes up to limit items in one go: fewer expensive reads of the shared
 * counters, and better batching.
 *
 * Remember:
 * - Pick the queue matching your thread counts exactly. One to one is the fastest.
 * - Bounded + non-blocking: always handle offer() == false and poll() == null.
 * - Capacity is rounded up to a power of two.
 */
public final class Q4 {

    public static void main(String[] args) throws InterruptedException {
        if (JvmFlags.relaunchWith(JvmFlags.AGRONA, Q4.class, args)) {
            return;
        }

        int messages = 1_000_000;
        OneToOneConcurrentArrayQueue<Integer> queue = new OneToOneConcurrentArrayQueue<>(1_000);
        System.out.println("capacity: " + queue.capacity());                        // 1024

        long[] fullCount = new long[1];
        Thread producer = Thread.ofPlatform().name("producer").start(() -> {
            for (int i = 0; i < messages; i++) {
                Integer message = i & 127;                       // cached Integers, so this test doesn't allocate
                while (!queue.offer(message)) {                  // full: retry (spin)
                    fullCount[0]++;
                    Thread.onSpinWait();
                }
            }
        });

        long[] sum = new long[1];
        long[] received = new long[1];
        Thread consumer = Thread.ofPlatform().name("consumer").start(() -> {
            while (received[0] < messages) {
                int drained = queue.drain(value -> sum[0] += value, 256);   // up to 256 at a time
                if (drained == 0) {
                    Thread.onSpinWait();                         // empty: nothing to do yet
                }
                received[0] += drained;
            }
        });

        producer.join();
        consumer.join();
        long expected = 0;
        for (int i = 0; i < messages; i++) {
            expected += i & 127;
        }
        System.out.printf("received %,d, sum correct? %b, producer found the queue full %,d times%n",
                received[0], sum[0] == expected, fullCount[0]);
        // received 1,000,000, sum correct? true, (the full count varies)

        ManyToOneConcurrentArrayQueue<String> small = new ManyToOneConcurrentArrayQueue<>(2);
        System.out.println(small.offer("a") + " " + small.offer("b") + " " + small.offer("c"));   // true true false
        System.out.println(small.poll() + " " + small.poll() + " " + small.poll());              // a b null
    }
}
