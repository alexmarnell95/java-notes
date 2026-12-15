package disruptor.examples;

import com.lmax.disruptor.RingBuffer;
import com.lmax.disruptor.dsl.Disruptor;
import com.lmax.disruptor.util.DaemonThreadFactory;

/**
 * Two handlers in parallel, then a third that runs after both: handleEventsWith(a, b).then(c).
 */
public final class PipelineExample {

    static final class PriceEvent {
        long price;
        long withTax;          // written by "tax", read by "print"
    }

    public static void main(String[] args) {
        Disruptor<PriceEvent> disruptor = new Disruptor<>(PriceEvent::new, 1_024, DaemonThreadFactory.INSTANCE);
        disruptor
                .handleEventsWith(
                        (event, sequence, endOfBatch) -> event.withTax = event.price * 120 / 100,       // a
                        (event, sequence, endOfBatch) -> { /* e.g. audit, in parallel with a */ })       // b
                .then((event, sequence, endOfBatch) ->                                                   // c
                        System.out.println(event.price + " -> " + event.withTax));
        RingBuffer<PriceEvent> ring = disruptor.start();

        for (long price : new long[] {100, 250}) {
            ring.publishEvent((event, sequence, p) -> event.price = p, price);
        }
        disruptor.shutdown();
        // 100 -> 120 / 250 -> 300
    }
}
