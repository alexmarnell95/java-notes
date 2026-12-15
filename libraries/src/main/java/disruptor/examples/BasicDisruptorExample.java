package disruptor.examples;

import com.lmax.disruptor.RingBuffer;
import com.lmax.disruptor.dsl.Disruptor;
import com.lmax.disruptor.util.DaemonThreadFactory;

/**
 * Create a Disruptor, add a handler, publish events, shut down.
 */
public final class BasicDisruptorExample {

    static final class MessageEvent {         // mutable: preallocated once, reused for every message
        String text;
    }

    public static void main(String[] args) {
        Disruptor<MessageEvent> disruptor = new Disruptor<>(MessageEvent::new, 1_024, DaemonThreadFactory.INSTANCE);
        disruptor.handleEventsWith((event, sequence, endOfBatch) -> System.out.println(sequence + ": " + event.text));
        RingBuffer<MessageEvent> ring = disruptor.start();

        for (String text : new String[] {"hello", "from", "the", "disruptor"}) {
            ring.publishEvent((event, sequence, arg) -> event.text = arg, text);   // fill in the next event
        }
        disruptor.shutdown();                  // waits for the handler to finish
        // 0: hello / 1: from / 2: the / 3: disruptor
    }
}
