package jmh.questions.answers;

import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.LongAdder;
import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Mode;
import org.openjdk.jmh.annotations.OutputTimeUnit;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.State;
import support.Bench;

/**
 * Q6: Multi-threaded benchmarks: AtomicLong vs LongAdder.
 *
 * @State(Scope.Benchmark) shares ONE instance between all benchmark threads, and @Threads(n) (or
 * .threads(n) in the options) sets how many threads call the method at once. The score is the total
 * across all threads.
 *
 * Results:
 * - 1 thread: all three are cheap. synchronized and AtomicLong are a few ns. No contention.
 * - 4 threads: synchronized and AtomicLong get SLOWER in total, not faster. Every thread fights over
 *   the same cache line (and the same lock), which has to bounce between CPU cores (see
 *   low-latency/falsesharing). AtomicLong's compare-and-swap keeps failing and retrying.
 * - LongAdder SCALES: each thread mostly updates its own cell (a separate cache line), and sum() adds
 *   up the cells only when read.
 *
 * Remember:
 * - Contention, not the operation itself, dominates multi-threaded cost.
 * - LongAdder for counters with many writers and occasional reads (metrics, stats). AtomicLong when you
 *   need the exact current value on every update (e.g. id generation).
 * - Benchmark with the real number of threads. Single-threaded results can be completely misleading.
 */
@State(Scope.Benchmark)
@BenchmarkMode(Mode.Throughput)
@OutputTimeUnit(TimeUnit.MICROSECONDS)
public class Q6 {

    final AtomicLong atomic = new AtomicLong();
    final LongAdder adder = new LongAdder();
    long plain;

    @Benchmark
    public synchronized long synchronizedIncrement() {
        return ++plain;
    }

    @Benchmark
    public long atomicLong() {
        return atomic.incrementAndGet();
    }

    @Benchmark
    public void longAdder() {
        adder.increment();
    }

    public static void main(String[] args) {
        System.out.println("available processors: " + Runtime.getRuntime().availableProcessors());
        Bench.run(Q6.class, o -> o.threads(1));
        Bench.run(Q6.class, o -> o.threads(4));
        // ops/us in TOTAL across threads, roughly:
        //                          1 thread    4 threads
        // synchronizedIncrement    ~ 60        ~ 35      slower!
        // atomicLong               ~ 150       ~ 60      slower!
        // longAdder                ~ 125       ~ 490     scales
    }
}
