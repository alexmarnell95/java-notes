package features.falsesharing.questions.answers;

import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;

/**
 * Q6: Putting it together: padding a producer/consumer hand-off.
 *
 * A producer writes messages into a small array (ring) and publishes its sequence. A consumer reads them
 * and publishes ITS sequence, so the producer knows which slots it can reuse. Each sequence has a single
 * writer, published with setRelease and read with getAcquire (varhandles Q4/Q6). That's the shape of
 * every SPSC queue (algorithms/ringbuffer).
 *
 * 1. SIDE BY SIDE: both sequences in one cache line. Each thread writes its own sequence and reads the
 *    other's on every message, so the line bounces between the cores constantly: false sharing on top of
 *    the sharing the algorithm really needs.
 * 2. PADDED (class-hierarchy padding, Q2): each sequence has its own line. Better, but each side still
 *    reads the other's sequence on EVERY message, and that line has just been written by the other core:
 *    TRUE sharing, which padding can't remove (Q5).
 * 3. PADDED + CACHED: each side keeps a private copy of the other's sequence, and only re-reads the real
 *    one when the ring looks full (producer) or empty (consumer). One read of the shared line now covers
 *    many messages. This is what real SPSC queues do (JCTools, Agrona, the Disruptor's cached gating
 *    sequence).
 *
 * Remember:
 * - In a producer/consumer pair, the producer's and the consumer's hot fields must be on different lines.
 * - Then cut the TRUE sharing too: cache the other side's sequence, and re-read it only when you must.
 * - Padding + single writer + release/acquire + cached sequences = the recipe for fast inter-thread queues.
 */
public final class Q6 {

    static final int SIZE = 1_024;                     // ring slots (a power of 2)
    static final long MESSAGES = 100_000_000L;

    /** Unpadded: both sequences in one small object. */
    static final class Unpadded {
        long producerSequence;
        long consumerSequence;
        final long[] ring = new long[SIZE];

        static final VarHandle PRODUCER;
        static final VarHandle CONSUMER;

        static {
            try {
                PRODUCER = MethodHandles.lookup().findVarHandle(Unpadded.class, "producerSequence", long.class);
                CONSUMER = MethodHandles.lookup().findVarHandle(Unpadded.class, "consumerSequence", long.class);
            } catch (ReflectiveOperationException e) {
                throw new ExceptionInInitializerError(e);
            }
        }
    }

    static class PadLeft {
        long p01, p02, p03, p04, p05, p06, p07, p08, p09, p10, p11, p12, p13, p14, p15;
    }

    static class ProducerField extends PadLeft {
        long producerSequence;
    }

    static class PadMiddle extends ProducerField {
        long p21, p22, p23, p24, p25, p26, p27, p28, p29, p30, p31, p32, p33, p34, p35;
    }

    static class ConsumerField extends PadMiddle {
        long consumerSequence;
    }

    /** Padded: 120 bytes between the two sequences, and 120 after (class-hierarchy padding, Q2). */
    static final class Padded extends ConsumerField {
        long p41, p42, p43, p44, p45, p46, p47, p48, p49, p50, p51, p52, p53, p54, p55;
        final long[] ring = new long[SIZE];

        static final VarHandle PRODUCER;
        static final VarHandle CONSUMER;

        static {
            try {
                PRODUCER = MethodHandles.lookup().findVarHandle(ProducerField.class, "producerSequence", long.class);
                CONSUMER = MethodHandles.lookup().findVarHandle(ConsumerField.class, "consumerSequence", long.class);
            } catch (ReflectiveOperationException e) {
                throw new ExceptionInInitializerError(e);
            }
        }
    }

    /** Runs the hand-off; returns millions of messages per second. */
    static double run(Object queue, long[] ring, VarHandle producer, VarHandle consumer, boolean cache) throws InterruptedException {
        long[] checksum = new long[1];
        Thread consumerThread = new Thread(() -> {
            long sum = 0;
            long available = 0;                                           // cached copy of the producer's sequence
            for (long next = 0; next < MESSAGES; next++) {
                if (!cache || next >= available) {
                    while ((available = (long) producer.getAcquire(queue)) <= next) {   // wait for the message
                        Thread.onSpinWait();
                    }
                }
                sum += ring[(int) (next & (SIZE - 1))];
                consumer.setRelease(queue, next + 1);                    // the slot can be reused
            }
            checksum[0] = sum;
        });
        long start = System.nanoTime();
        consumerThread.start();
        long consumed = 0;                                                // cached copy of the consumer's sequence
        for (long next = 0; next < MESSAGES; next++) {
            if (!cache || next - consumed >= SIZE) {
                while (next - (consumed = (long) consumer.getAcquire(queue)) >= SIZE) {  // ring full: wait
                    Thread.onSpinWait();
                }
            }
            ring[(int) (next & (SIZE - 1))] = next;
            producer.setRelease(queue, next + 1);                        // publish
        }
        consumerThread.join();
        double seconds = (System.nanoTime() - start) / 1e9;
        if (checksum[0] != MESSAGES * (MESSAGES - 1) / 2) {
            throw new AssertionError("lost a message");
        }
        return MESSAGES / seconds / 1e6;
    }

    public static void main(String[] args) throws InterruptedException {
        for (int round = 1; round <= 3; round++) {
            Unpadded unpadded = new Unpadded();
            double sideBySide = run(unpadded, unpadded.ring, Unpadded.PRODUCER, Unpadded.CONSUMER, false);
            Padded padded = new Padded();
            double paddedRate = run(padded, padded.ring, Padded.PRODUCER, Padded.CONSUMER, false);
            Padded paddedCached = new Padded();
            double cachedRate = run(paddedCached, paddedCached.ring, Padded.PRODUCER, Padded.CONSUMER, true);
            System.out.printf("round %d: side by side %5.1f   padded %5.1f   padded + cached %6.1f   (millions of messages/s)%n",
                    round, sideBySide, paddedRate, cachedRate);
        }
        // round N: side by side ~18   padded ~21-24   padded + cached ~90-140   (millions of messages/s)
        // Padding alone helps a little. Cutting the true sharing as well is what makes it 5 times faster.
    }
}
