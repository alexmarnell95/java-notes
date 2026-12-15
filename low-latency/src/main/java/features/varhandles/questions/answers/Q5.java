package features.varhandles.questions.answers;

import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;
import java.util.concurrent.TimeUnit;
import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Mode;
import org.openjdk.jmh.annotations.OutputTimeUnit;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.State;
import support.Bench;

/**
 * Q5: What the weaker modes cost and save: a benchmark.
 *
 * Each benchmark writes an incrementing value to a field with a different mode (one thread, so this
 * measures the cost of the instruction itself, with no contention).
 *
 * Results on x86 (measured here, including the ++counter and JMH's own overhead):
 *   plain, opaque, release   ~1.5 ns   all compile to a plain store
 *   volatile write           ~6.4 ns   a store PLUS a full fence (lock addl), which waits for the
 *                                      store buffer to drain to the cache
 *   getAndAdd                ~6.4 ns   lock xadd: an atomic read-modify-write, also a full fence
 * Volatile and atomic writes cost about 4 times more than release writes. In a loop that publishes
 * millions of messages a second, that's the difference setRelease makes. (On ARM the gaps are
 * different, but release is still cheaper than volatile.)
 *
 * Reads aren't shown: on x86, plain, opaque, acquire and volatile READS are all plain loads. Their cost
 * is in what the JIT is no longer allowed to do (hoist or merge reads), not in an instruction.
 *
 * Remember:
 * - On x86, a volatile write or any atomic operation costs a full fence (~5-20 ns). Release writes cost
 *   no more than plain ones.
 * - Single-writer designs (Q6) avoid atomics entirely: just setRelease.
 * - Measure with JMH: one or two nanoseconds can't be measured with System.nanoTime around one call.
 */
@State(Scope.Thread)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.NANOSECONDS)
public class Q5 {

    long value;
    volatile long volatileValue;
    long counter;

    private static final VarHandle VALUE;

    static {
        try {
            VALUE = MethodHandles.lookup().findVarHandle(Q5.class, "value", long.class);
        } catch (ReflectiveOperationException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    @Benchmark
    public void plainWrite() {
        VALUE.set(this, ++counter);
    }

    @Benchmark
    public void opaqueWrite() {
        VALUE.setOpaque(this, ++counter);
    }

    @Benchmark
    public void releaseWrite() {
        VALUE.setRelease(this, ++counter);
    }

    @Benchmark
    public void volatileWrite() {
        volatileValue = ++counter;
    }

    @Benchmark
    public long atomicGetAndAdd() {
        return (long) VALUE.getAndAdd(this, 1L);
    }

    public static void main(String[] args) {
        Bench.run(Q5.class);
        // atomicGetAndAdd   ~6.4 ns/op
        // opaqueWrite       ~1.7 ns/op   (plain, opaque and release: the same within the noise)
        // plainWrite        ~1.8 ns/op
        // releaseWrite      ~1.5 ns/op
        // volatileWrite     ~6.4 ns/op
    }
}
