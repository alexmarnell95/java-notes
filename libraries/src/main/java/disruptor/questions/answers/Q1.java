package disruptor.questions.answers;

import com.lmax.disruptor.RingBuffer;
import com.lmax.disruptor.dsl.Disruptor;
import com.lmax.disruptor.util.DaemonThreadFactory;

/**
 * Q1: What the Disruptor is: a first ring buffer.
 *
 * The LMAX Disruptor is a very fast way to pass data between threads, built by LMAX (a financial
 * exchange) to process millions of orders per second on ONE business-logic thread. Queues such as
 * ArrayBlockingQueue were too slow: locks, contention on the head and tail, and garbage for every item.
 *
 * - RING BUFFER: a fixed-size array (a power of 2) of EVENTS, created once at start-up and reused forever.
 * - EVENT: a mutable object. Producers don't create events, they FILL IN the next free one. So nothing
 *   is allocated per message, and the events stay in the same memory (cache friendly).
 * - SEQUENCE: an ever-increasing long counter. The producer's sequence says what's been published, and
 *   each handler has its own sequence saying what it has processed. Slot = sequence & (size - 1).
 * - EVENT HANDLER: runs on its own thread, and gets each event in order: onEvent(event, sequence, endOfBatch).
 *   It must copy out anything it wants to keep, because the slot will be reused.
 * Publishing is two-phase: CLAIM the next sequence, write into its event, then PUBLISH it.
 *
 * Remember:
 * - Preallocated, reused, mutable events in a power-of-two ring. Nothing allocated per message.
 * - publishEvent(translator, arg) is the convenient form. ringBuffer.next() + get(seq) + publish(seq) is
 *   the low-level form (always publish in a finally).
 * - Never keep a reference to an event after onEvent returns: copy the data out.
 */
public final class Q1 {

    static final class TradeEvent {                 // mutable, reused
        long id;
        String symbol;
        long priceHundredths;

        @Override
        public String toString() {
            return "Trade{" + id + " " + symbol + " @ " + priceHundredths / 100.0 + "}";
        }
    }

    public static void main(String[] args) {
        Disruptor<TradeEvent> disruptor = new Disruptor<>(TradeEvent::new, 8, DaemonThreadFactory.INSTANCE);
        disruptor.handleEventsWith((event, sequence, endOfBatch) ->
                System.out.println("seq " + sequence + " slot " + (sequence & 7) + ": " + event
                        + (endOfBatch ? "  (end of batch)" : "")));
        RingBuffer<TradeEvent> ringBuffer = disruptor.start();

        String[] symbols = {"VOD", "BARC", "AZN"};
        for (long i = 0; i < 4; i++) {
            ringBuffer.publishEvent((event, sequence, id) -> {          // fill in the next free event
                event.id = id;
                event.symbol = symbols[(int) (id % 3)];
                event.priceHundredths = 10_000 + id * 25;
            }, i);
        }

        long sequence = ringBuffer.next();                              // the low-level form
        try {
            TradeEvent event = ringBuffer.get(sequence);
            event.id = 99;
            event.symbol = "LSEG";
            event.priceHundredths = 950_000;
        } finally {
            ringBuffer.publish(sequence);                               // ALWAYS publish a claimed sequence
        }

        disruptor.shutdown();                                           // waits until every event is handled
        // seq 0 slot 0: Trade{0 VOD @ 100.0} ... seq 4 slot 4: Trade{99 LSEG @ 9500.0}
        // (where the "end of batch" markers fall depends on timing)
    }
}
