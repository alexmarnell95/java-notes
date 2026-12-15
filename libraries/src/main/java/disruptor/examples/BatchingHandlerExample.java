package disruptor.examples;

import com.lmax.disruptor.EventHandler;
import com.lmax.disruptor.RingBuffer;
import com.lmax.disruptor.dsl.Disruptor;
import com.lmax.disruptor.util.DaemonThreadFactory;
import java.util.ArrayList;
import java.util.List;

/**
 * Collect events and flush once per batch, when endOfBatch is true.
 */
public final class BatchingHandlerExample {

    static final class LineEvent {
        String line;
    }

    static final class FlushingHandler implements EventHandler<LineEvent> {
        private final List<String> pending = new ArrayList<>();

        @Override
        public void onEvent(LineEvent event, long sequence, boolean endOfBatch) {
            pending.add(event.line);                 // copy the data out: the event will be reused
            if (endOfBatch) {
                System.out.println("flush " + pending.size() + " line(s): " + pending);
                pending.clear();
            }
        }
    }

    public static void main(String[] args) {
        Disruptor<LineEvent> disruptor = new Disruptor<>(LineEvent::new, 1_024, DaemonThreadFactory.INSTANCE);
        disruptor.handleEventsWith(new FlushingHandler());
        RingBuffer<LineEvent> ring = disruptor.start();
        for (int i = 1; i <= 6; i++) {
            ring.publishEvent((event, sequence, n) -> event.line = "line " + n, i);
        }
        disruptor.shutdown();
        // e.g. "flush 1 line(s): [line 1]" then "flush 5 line(s): [line 2, ..., line 6]": batch sizes depend on timing
    }
}
