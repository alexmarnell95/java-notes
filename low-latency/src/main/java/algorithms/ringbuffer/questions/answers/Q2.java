package algorithms.ringbuffer.questions.answers;

import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;

/**
 * Q2: Making it thread-safe for one producer and one consumer.
 *
 * The key observation: each sequence has exactly ONE writer.
 *   tail is written only by the producer; head only by the consumer.
 * So no compare-and-set is needed. Each side only needs to see the other's progress, in the right order:
 * - Producer: write the element into the slot, THEN tail.setRelease(tail + 1). The release makes sure
 *   the element is visible before the new tail is (varhandles Q4).
 * - Consumer: tail.getAcquire() FIRST, then read the element. After reading it, head.setRelease(head + 1),
 *   so the producer only reuses the slot once the consumer is done with it.
 * - Each side reads its OWN sequence with a plain read (nobody else writes it).
 *
 * Why a second producer breaks it: two producers could read the same tail, both write to the same slot
 * (one element is lost), and both set tail to the same value. Multiple writers need an atomic claim:
 * see mpscqueue.
 *
 * The test: 10 million values, sent in order. The consumer checks every value is exactly one more than
 * the last (nothing lost, duplicated or reordered) and adds them up.
 *
 * Remember:
 * - SPSC: each sequence has a single writer, so release/acquire is enough. No locks, no CAS.
 * - Producer: write the element, then release the tail. Consumer: acquire the tail, then read.
 * - Only ONE producer and ONE consumer. A second one on either side corrupts it.
 */
public final class Q2 {

    static final class ConcurrentLongRing {
        private final long[] buffer;
        private final int mask;
        private long head;                                       // written only by the consumer
        private long tail;                                       // written only by the producer

        private static final VarHandle HEAD;
        private static final VarHandle TAIL;

        static {
            try {
                HEAD = MethodHandles.lookup().findVarHandle(ConcurrentLongRing.class, "head", long.class);
                TAIL = MethodHandles.lookup().findVarHandle(ConcurrentLongRing.class, "tail", long.class);
            } catch (ReflectiveOperationException e) {
                throw new ExceptionInInitializerError(e);
            }
        }

        ConcurrentLongRing(int capacity) {
            buffer = new long[capacity];
            mask = capacity - 1;
        }

        /** Producer thread only. */
        boolean offer(long value) {
            long currentTail = tail;                                       // our own: a plain read is fine
            if (currentTail - (long) HEAD.getAcquire(this) == buffer.length) {
                return false;
            }
            buffer[(int) (currentTail & mask)] = value;                    // 1. the element
            TAIL.setRelease(this, currentTail + 1);                        // 2. then publish
            return true;
        }

        /** Consumer thread only. Returns false if empty; otherwise puts the value in out[0]. */
        boolean poll(long[] out) {
            long currentHead = head;
            if (currentHead == (long) TAIL.getAcquire(this)) {             // 1. acquire the tail
                return false;
            }
            out[0] = buffer[(int) (currentHead & mask)];                   // 2. then read the element
            HEAD.setRelease(this, currentHead + 1);                        // 3. free the slot
            return true;
        }
    }

    public static void main(String[] args) throws InterruptedException {
        long count = 10_000_000;
        ConcurrentLongRing ring = new ConcurrentLongRing(1_024);
        long[] result = new long[3];                                       // sum, out-of-order count, last
        Thread consumer = new Thread(() -> {
            long[] out = new long[1];
            long expected = 1;
            long sum = 0;
            long wrong = 0;
            while (expected <= count) {
                if (ring.poll(out)) {
                    if (out[0] != expected) {
                        wrong++;
                    }
                    sum += out[0];
                    expected = out[0] + 1;
                } else {
                    Thread.onSpinWait();
                }
            }
            result[0] = sum;
            result[1] = wrong;
        });
        consumer.start();
        long start = System.nanoTime();
        for (long v = 1; v <= count; v++) {
            while (!ring.offer(v)) {
                Thread.onSpinWait();
            }
        }
        consumer.join();
        double seconds = (System.nanoTime() - start) / 1e9;
        System.out.printf("sum %,d (expected %,d), out of order: %d, %.1f million values/s%n",
                result[0], count * (count + 1) / 2, result[1], count / seconds / 1e6);
        // sum 50,000,005,000,000 (expected 50,000,005,000,000), out of order: 0, ~48 million values/s
    }
}
