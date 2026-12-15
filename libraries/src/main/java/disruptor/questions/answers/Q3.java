package disruptor.questions.answers;

import com.lmax.disruptor.EventHandler;
import com.lmax.disruptor.RingBuffer;
import com.lmax.disruptor.dsl.Disruptor;
import com.lmax.disruptor.util.DaemonThreadFactory;

/**
 * Q3: Pipelines and diamonds: handler dependencies.
 *
 *                   /-> journal   (write to disk) --\
 *   producer -> ring                                  >-> business logic
 *                   \-> replicate (send to backup) -/
 *
 * disruptor.handleEventsWith(journal, replicate).then(business)
 *
 * journal and replicate each run on their own thread, IN PARALLEL, over the SAME events in the same
 * ring buffer. business has its own thread, and only sees an event after BOTH have finished with it.
 * The Disruptor tracks this with sequences: business waits until min(journal sequence,
 * replicate sequence) has passed the event. LMAX's business logic only processes an order once it's
 * safely on disk AND on the backup.
 *
 * Compared with chaining queues (queue -> thread -> queue -> thread): there's no copying between
 * stages, no extra queues, and a diamond like this is hard to build with queues at all. Every stage
 * reads the same preallocated event. Earlier stages may even WRITE fields that later stages read
 * (each field must have one writer).
 *
 * Remember:
 * - handleEventsWith(a, b) = parallel. .then(c) = c runs after both a and b, per event.
 * - All stages share one ring buffer, and the event is handed on without being copied.
 * - The ring can't wrap around past the SLOWEST handler, so one slow stage slows the producer (back pressure).
 */
public final class Q3 {

    static final class OrderEvent {
        long orderId;
        volatile boolean journalled;       // written by the journal stage
        volatile boolean replicated;       // written by the replication stage
    }

    public static void main(String[] args) {
        Disruptor<OrderEvent> disruptor = new Disruptor<>(OrderEvent::new, 1_024, DaemonThreadFactory.INSTANCE);

        EventHandler<OrderEvent> journal = (event, sequence, endOfBatch) -> event.journalled = true;
        EventHandler<OrderEvent> replicate = (event, sequence, endOfBatch) -> event.replicated = true;
        long[] processed = new long[1];
        long[] violations = new long[1];
        EventHandler<OrderEvent> business = (event, sequence, endOfBatch) -> {
            if (!event.journalled || !event.replicated) {
                violations[0]++;                   // would mean it ran too early
            }
            processed[0]++;
        };

        disruptor.handleEventsWith(journal, replicate).then(business);
        RingBuffer<OrderEvent> ring = disruptor.start();

        for (long i = 0; i < 1_000_000; i++) {
            long sequence = ring.next();
            OrderEvent event = ring.get(sequence);
            event.orderId = i;
            event.journalled = false;              // reset the reused event
            event.replicated = false;
            ring.publish(sequence);
        }
        disruptor.shutdown();

        System.out.printf("business processed %,d orders, %d before they were journalled and replicated%n",
                processed[0], violations[0]);
        // business processed 1,000,000 orders, 0 before they were journalled and replicated
    }
}
