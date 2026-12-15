package algorithms.objectpool.questions.answers;

import algorithms.ringbuffer.examples.SpscRingBuffer;
import support.Jvm;

/**
 * Q5: Putting it together: a garbage-free pipeline between two threads.
 *
 * The producer creates N Order objects at start-up. Then, for every message:
 *   producer: take a free Order from the RETURN ring (or wait), fill in every field, offer it to the WORK ring
 *   consumer: poll from the WORK ring, process it, reset it, offer it back to the RETURN ring
 * The return ring IS the pool, so each ring has one producer and one consumer, so plain SPSC rings
 * (ringbuffer) are enough: no locks, no CAS, no ABA, no allocation. Each object is acquired on one
 * thread and released on another, the case Q3's ThreadLocal pools can't handle.
 * This is how the Disruptor works too (its ring holds pre-allocated events that are reused forever), and
 * Aeron/Agrona's designs pass buffers rather than objects for the same reason.
 *
 * Measured: bytes allocated by each thread while passing 5,000,000 messages (after a warm-up round).
 *
 * Remember:
 * - Cross-thread reuse: send objects back to their owner through a queue (the queue IS the pool).
 * - With SPSC rings both ways, the whole pipeline is lock-free and allocation-free.
 * - The pool size bounds the messages in flight: natural back-pressure.
 */
public final class Q5 {

    static final class Order {
        long id;
        long price;
        int quantity;

        void reset() {
            id = 0;
            price = 0;
            quantity = 0;
        }
    }

    static final int POOL_SIZE = 1_024;

    public static void main(String[] args) throws InterruptedException {
        SpscRingBuffer<Order> work = new SpscRingBuffer<>(POOL_SIZE);
        SpscRingBuffer<Order> pool = new SpscRingBuffer<>(POOL_SIZE);        // the free objects
        for (int i = 0; i < POOL_SIZE; i++) {
            pool.offer(new Order());                                         // the only allocations
        }
        for (int round = 1; round <= 2; round++) {
            int messages = 5_000_000;
            long[] consumerResult = new long[2];                             // notional, allocated bytes
            Thread consumer = new Thread(() -> {
                long before = Jvm.allocatedBytes();
                long notional = 0;
                for (int received = 0; received < messages; ) {
                    Order order = work.poll();
                    if (order == null) {
                        Thread.onSpinWait();
                        continue;
                    }
                    notional += order.price * order.quantity;               // "process" it
                    order.reset();
                    while (!pool.offer(order)) {                             // give it back
                        Thread.onSpinWait();
                    }
                    received++;
                }
                consumerResult[0] = notional;
                consumerResult[1] = Jvm.allocatedBytes() - before;
            });
            consumer.start();
            long before = Jvm.allocatedBytes();
            long start = System.nanoTime();
            for (int i = 0; i < messages; i++) {
                Order order;
                while ((order = pool.poll()) == null) {                      // acquire (wait if all in flight)
                    Thread.onSpinWait();
                }
                order.id = i;
                order.price = 7_200 + i % 50;
                order.quantity = 1 + i % 10;
                while (!work.offer(order)) {
                    Thread.onSpinWait();
                }
            }
            long producerBytes = Jvm.allocatedBytes() - before;
            consumer.join();
            double rate = messages / ((System.nanoTime() - start) / 1e9) / 1e6;
            System.out.printf("round %d: %,d messages at %.1f million/s, allocated per message: producer %.4f bytes, consumer %.4f bytes%n",
                    round, messages, rate, producerBytes / (double) messages, consumerResult[1] / (double) messages);
        }
        // round 1: 5,000,000 messages at ~14 million/s, allocated per message: producer 0.0005 bytes, consumer 0.0004 bytes
        // round 2: 5,000,000 messages at ~19-32 million/s, allocated per message: producer 0.0001 bytes, consumer 0.0000 bytes
        // (a few hundred bytes in total, from the JVM itself: nothing per message)
    }
}
