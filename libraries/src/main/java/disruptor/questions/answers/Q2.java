package disruptor.questions.answers;

import com.lmax.disruptor.EventHandler;
import com.lmax.disruptor.RingBuffer;
import com.lmax.disruptor.dsl.Disruptor;
import com.lmax.disruptor.util.DaemonThreadFactory;

/**
 * Q2: Batching with endOfBatch.
 *
 * When the handler is ready for more, it takes ALL the events published since it last looked, in one
 * go. onEvent is still called once per event, and endOfBatch is true on the last one. So a handler can
 * buffer events and do its expensive work (a disk write, a network send, a flush) ONCE per batch.
 *
 * Batching is AUTOMATIC and ADAPTIVE:
 * - light load: batches of 1, so each event goes out immediately (lowest latency)
 * - heavy load: the handler falls behind, so the next batch contains everything that queued up. One
 *   write now covers many events, the handler catches up, and latency stays bounded.
 * No timer, and no "wait until we have 100" (which would add latency when it's quiet).
 *
 * Here each "disk write" costs 20 µs. 100,000 events written one at a time would take 2 seconds. With
 * endOfBatch, the batches grow until the handler keeps up.
 *
 * Remember:
 * - endOfBatch = "do the expensive flush now". Automatic batching, without adding latency.
 * - onBatchStart(batchSize, queueDepth) tells you each batch's size in advance (Disruptor 4).
 * - LMAX's journaller and replicator use exactly this, writing many events per disk write.
 */
public final class Q2 {

    static final class ValueEvent {
        long value;
    }

    static final class BatchingWriter implements EventHandler<ValueEvent> {
        long pending;
        long writes;
        long eventsWritten;
        long largestBatch;

        @Override
        public void onEvent(ValueEvent event, long sequence, boolean endOfBatch) {
            pending++;                                // cheap: remember it
            if (endOfBatch) {
                slowDiskWrite();                      // expensive: once per batch
                writes++;
                eventsWritten += pending;
                largestBatch = Math.max(largestBatch, pending);
                pending = 0;
            }
        }

        static void slowDiskWrite() {
            long end = System.nanoTime() + 20_000;   // 20 µs, the same however many events
            while (System.nanoTime() < end) {
                Thread.onSpinWait();
            }
        }
    }

    public static void main(String[] args) {
        Disruptor<ValueEvent> disruptor = new Disruptor<>(ValueEvent::new, 4_096, DaemonThreadFactory.INSTANCE);
        BatchingWriter writer = new BatchingWriter();
        disruptor.handleEventsWith(writer);
        RingBuffer<ValueEvent> ring = disruptor.start();

        long start = System.nanoTime();
        int events = 100_000;
        for (int i = 0; i < events; i++) {
            long sequence = ring.next();
            ring.get(sequence).value = i;
            ring.publish(sequence);
        }
        disruptor.shutdown();
        long millis = (System.nanoTime() - start) / 1_000_000;

        System.out.printf("%,d events in %,d writes: average batch %.0f, largest %,d, took %,d ms%n",
                writer.eventsWritten, writer.writes, (double) writer.eventsWritten / writer.writes, writer.largestBatch, millis);
        System.out.printf("one write per event would have taken about %,d ms%n", events * 20 / 1_000);
        // e.g. 100,000 events in 271 writes: average batch 369, largest 4,096, took 138 ms
        // one write per event would have taken about 2,000 ms
    }
}
