package chroniclequeue.questions.answers;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.atomic.AtomicBoolean;
import net.openhft.chronicle.bytes.MethodReader;
import net.openhft.chronicle.queue.ChronicleQueue;
import org.HdrHistogram.Histogram;
import support.JvmFlags;

/**
 * Q5: Putting it together: low-latency messaging between threads.
 *
 * The writer stamps each tick with System.nanoTime() and writes it through a method writer. The reader
 * thread busy-polls a method reader. For each tick it records (now - sentAt) in a histogram: the time
 * from "write started" to "reader has it", through a PERSISTED queue.
 *
 * Typical results are well under a microsecond at the median. The message really is on its way to
 * disk (the OS flushes the mapped pages in the background), and another PROCESS could read it just as
 * fast.
 * Slow outliers (p99.9, max) come from page faults when a new chunk of the file is mapped, and from
 * the OS. Production systems use pretouching (mapping ahead), pinned threads, and Linux.
 *
 * Remember:
 * - Writing to Chronicle Queue costs about as much as writing to memory, because it IS writing to
 *   (mapped) memory.
 * - Measure from the write's timestamp to the reader, as here, and report the percentiles.
 * - Primitive arguments (long, double) in the method writer interface avoid creating message objects.
 */
public final class Q5 {

    public interface PriceTicks {
        void tick(long sentAtNanos, long instrumentId, double price);
    }

    public static void main(String[] args) throws Exception {
        if (JvmFlags.relaunchWith(JvmFlags.CHRONICLE, Q5.class, args)) {
            return;
        }
        Path dir = Files.createTempDirectory("chronicle-q5");
        int warmup = 50_000;
        int measured = 100_000;
        Histogram latency = new Histogram(10_000_000_000L, 3);

        try (ChronicleQueue queue = ChronicleQueue.single(dir.toString())) {
            AtomicBoolean ready = new AtomicBoolean();
            long[] received = new long[1];
            Thread readerThread = Thread.ofPlatform().name("reader").start(() -> {
                MethodReader reader = queue.createTailer().methodReader((PriceTicks) (sentAt, instrument, price) -> {
                    long delay = System.nanoTime() - sentAt;
                    if (received[0]++ >= warmup) {
                        latency.recordValue(delay);
                    }
                });
                ready.set(true);
                while (received[0] < warmup + measured) {
                    if (!reader.readOne()) {
                        Thread.onSpinWait();                   // busy-poll for the lowest latency
                    }
                }
            });
            while (!ready.get()) {
                Thread.onSpinWait();
            }

            PriceTicks writer = queue.createAppender().methodWriter(PriceTicks.class);
            for (int i = 0; i < warmup + measured; i++) {
                writer.tick(System.nanoTime(), i % 100, 100.0 + (i % 50) * 0.01);
                long pause = System.nanoTime() + 10_000;      // about 100,000 messages a second
                while (System.nanoTime() < pause) {
                    Thread.onSpinWait();
                }
            }
            readerThread.join();
        }

        System.out.printf("%,d messages: p50 %,d ns, p90 %,d ns, p99 %,d ns, p99.9 %,d ns, max %,d ns%n",
                latency.getTotalCount(), latency.getValueAtPercentile(50), latency.getValueAtPercentile(90),
                latency.getValueAtPercentile(99), latency.getValueAtPercentile(99.9), latency.getMaxValue());
        // e.g. 100,000 messages: p50 600 ns, p90 ~ 1,000 ns. p99 and above vary a lot between runs (from 6 us
        // to 10 ms here): one stall of a few ms creates a backlog, and every message in it is late
    }
}
