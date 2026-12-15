package features.varhandles.questions.answers;

import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;
import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Mode;
import org.openjdk.jmh.annotations.OutputTimeUnit;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.State;
import support.Bench;

/**
 * Q6: Putting it together: a single-writer sequence counter.
 *
 * THE SINGLE-WRITER PRINCIPLE: if only ONE thread ever writes a variable, it never needs an atomic
 * read-modify-write. It reads its own last value (a plain read is fine: it wrote it), adds 1, and
 * publishes with setRelease. Readers on other threads use getAcquire, and see a value that only goes up,
 * along with everything the writer did before publishing it.
 *
 * Compared with AtomicLong.incrementAndGet() (lock xadd, a full fence, ~6 ns), the single-writer
 * increment is a plain store (~1.3 ns, about 5 times faster). The Disruptor's Sequence, Agrona's counters
 * and Aeron's position counters all follow this design. They also PAD the field, so that other hot
 * fields don't share its cache line (see falsesharing).
 *
 * The check: a writer thread counts to 50,000,000 while a reader samples it, and the values the reader
 * sees must never go DOWN.
 *
 * Remember:
 * - One writer per variable means no CAS and no lock: plain read + setRelease.
 * - Readers use getAcquire, and see a value that only increases, plus everything published before it.
 * - This only works if there really is one writer. Two writers lose updates (memory model Q4).
 */
@State(Scope.Thread)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.NANOSECONDS)
public class Q6 {

    /** A counter that only ONE thread may increment. Any thread may read it. */
    public static final class Sequence {
        private long value;

        private static final VarHandle VALUE;

        static {
            try {
                VALUE = MethodHandles.lookup().findVarHandle(Sequence.class, "value", long.class);
            } catch (ReflectiveOperationException e) {
                throw new ExceptionInInitializerError(e);
            }
        }

        /** Writer thread only. */
        public long increment() {
            long next = value + 1;                 // plain read: only this thread writes it
            VALUE.setRelease(this, next);
            return next;
        }

        /** Any thread. */
        public long get() {
            return (long) VALUE.getAcquire(this);
        }
    }

    final Sequence sequence = new Sequence();
    final AtomicLong atomic = new AtomicLong();

    @Benchmark
    public long singleWriterIncrement() {
        return sequence.increment();
    }

    @Benchmark
    public long atomicIncrement() {
        return atomic.incrementAndGet();
    }

    static void checkOrdering() throws InterruptedException {
        Sequence shared = new Sequence();
        long target = 50_000_000;
        Thread writer = new Thread(() -> {
            for (long i = 0; i < target; i++) {
                shared.increment();
            }
        });
        writer.start();
        long last = 0;
        long samples = 0;
        long wentDown = 0;
        while (last < target) {
            long now = shared.get();
            if (now < last) {
                wentDown++;
            }
            last = now;
            samples++;
        }
        writer.join();
        System.out.printf("reader took %,d samples, final value %,d, times it went down: %d%n", samples, last, wentDown);
    }

    public static void main(String[] args) throws InterruptedException {
        checkOrdering();
        Bench.run(Q6.class);
        // reader took ~21,000,000 samples, final value 50,000,000, times it went down: 0
        // atomicIncrement         ~6.4 ns/op
        // singleWriterIncrement   ~1.3 ns/op
    }
}
