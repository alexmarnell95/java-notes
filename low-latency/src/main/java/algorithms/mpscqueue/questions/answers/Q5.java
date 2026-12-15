package algorithms.mpscqueue.questions.answers;

import algorithms.mpscqueue.examples.MpscArrayQueue;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ConcurrentLinkedQueue;
import support.Jvm;

/**
 * Q5: Putting it together: against the JDK queues.
 *
 * 3 producers each send 5,000,000 pre-created messages to 1 consumer, through:
 * - ArrayBlockingQueue: one lock for everyone (producers AND the consumer contend).
 * - ConcurrentLinkedQueue: lock-free (Michael-Scott queue), multi-consumer too, a Node per element.
 * - LinkedMpscQueue (Q4): wait-free producers, a Node per element.
 * - MpscArrayQueue (Q3): CAS to claim, no allocation, bounded.
 * Producers' allocation is measured per message on one producer thread.
 *
 * Results here: the two MPSC queues are about twice as fast as the general-purpose ones, and the array
 * queue allocates nothing. The linked queue's getAndSet never fails, so it needs no backoff; the array
 * queue's CAS claim does fail under contention, and needed backoff (see examples/MpscArrayQueue) to keep
 * up. Either way, all producers contend on ONE tail cache line, so MPSC queues scale less well than SPSC. For the highest rates, give each producer its own SPSC
 * queue and have the consumer poll them all.
 *
 * Remember:
 * - Pick the most specific queue that fits: MPSC beats MPMC queues for many-to-one.
 * - Array-based queues: no garbage, and back-pressure when full. Linked: unbounded, a node per message.
 * - In production: JCTools (MpscArrayQueue, MpscUnboundedArrayQueue...) or Agrona (ManyToOneConcurrentArrayQueue).
 */
public final class Q5 {

    interface Queue {
        boolean offer(Integer value);

        Integer poll();
    }

    static final int PRODUCERS = 3;
    static final int PER_PRODUCER = 5_000_000;
    static final Integer MESSAGE = 1_000;

    static String run(String name, Queue queue) throws InterruptedException {
        long[] producerBytes = new long[1];
        long start = System.nanoTime();
        for (int p = 0; p < PRODUCERS; p++) {
            boolean measure = p == 0;
            Thread.ofPlatform().start(() -> {
                long before = measure ? Jvm.allocatedBytes() : 0;
                for (int i = 0; i < PER_PRODUCER; i++) {
                    while (!queue.offer(MESSAGE)) {
                        Thread.onSpinWait();
                    }
                }
                if (measure) {
                    producerBytes[0] = Jvm.allocatedBytes() - before;
                }
            });
        }
        long received = 0;
        while (received < (long) PRODUCERS * PER_PRODUCER) {
            if (queue.poll() != null) {
                received++;
            } else {
                Thread.onSpinWait();
            }
        }
        double rate = received / ((System.nanoTime() - start) / 1e9) / 1e6;
        Thread.sleep(50);                                           // let the measured producer record its bytes
        return String.format("%-22s %5.1f million/s   %5.1f bytes allocated per message", name, rate, producerBytes[0] / (double) PER_PRODUCER);
    }

    public static void main(String[] args) throws InterruptedException {
        for (int round = 1; round <= 2; round++) {
            ArrayBlockingQueue<Integer> abq = new ArrayBlockingQueue<>(4_096);
            ConcurrentLinkedQueue<Integer> clq = new ConcurrentLinkedQueue<>();
            Q4.LinkedMpscQueue<Integer> linked = new Q4.LinkedMpscQueue<>();
            MpscArrayQueue<Integer> array = new MpscArrayQueue<>(4_096);
            System.out.println("round " + round);
            System.out.println("  " + run("ArrayBlockingQueue", wrap(abq::offer, abq::poll)));
            System.out.println("  " + run("ConcurrentLinkedQueue", wrap(clq::offer, clq::poll)));
            System.out.println("  " + run("LinkedMpscQueue (Q4)", wrap(v -> {
                linked.offer(v);
                return true;
            }, linked::poll)));
            System.out.println("  " + run("MpscArrayQueue (Q3)", wrap(array::offer, array::poll)));
        }
        // ArrayBlockingQueue        9.3 million/s     0.5 bytes allocated per message
        // ConcurrentLinkedQueue     8.6 million/s    24.0 bytes allocated per message
        // LinkedMpscQueue (Q4)     21.1 million/s    24.0 bytes allocated per message
        // MpscArrayQueue (Q3)      19.3 million/s     0.0 bytes allocated per message
    }

    static Queue wrap(java.util.function.Predicate<Integer> offer, java.util.function.Supplier<Integer> poll) {
        return new Queue() {
            public boolean offer(Integer value) {
                return offer.test(value);
            }

            public Integer poll() {
                return poll.get();
            }
        };
    }
}
