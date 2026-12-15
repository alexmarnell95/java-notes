package jmh.questions.answers;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Mode;
import org.openjdk.jmh.annotations.OutputTimeUnit;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.Setup;
import org.openjdk.jmh.annotations.State;
import org.openjdk.jmh.profile.GCProfiler;
import support.Bench;

/**
 * Q5: Measuring allocation with the GC profiler.
 *
 * Profilers run alongside a benchmark and add extra results. GCProfiler (-prof gc on the command line)
 * reports gc.alloc.rate.norm: the BYTES ALLOCATED PER OPERATION. That's very stable, unlike timings,
 * so it's a great number to track.
 *
 * Results:
 * - concat() builds a new String every call (tens of bytes per op).
 * - reuseBuilder() appends into one StringBuilder kept in the state: 0 B/op.
 * - boxedCount() uses keys and counts above 127 in a HashMap<Integer, Integer>, so every update boxes
 *   the key AND the new count: two new Integer objects (2 x 16 = 32 B/op). Only -128..127 are cached.
 * - arrayCount() does counts[key]++ on an int[]: 0 B/op, and about 10 times faster.
 *
 * Notice that reuseBuilder() is NOT faster per call than concat(): the JIT optimises concatenation very
 * well. Zero allocation is about avoiding GC work and pauses LATER, not about the speed of one call.
 *
 * Why it matters for latency: every allocated byte must eventually be collected. Allocating fast means
 * more frequent GCs, and GC pauses are the classic cause of latency spikes (p99.9, Q2). Low-latency Java
 * aims for ZERO allocation on the hot path once warmed up (see low-latency/garbagefree, and Agrona's
 * primitive collections).
 *
 * Remember:
 * - addProfiler(GCProfiler.class) (or -prof gc). Look at gc.alloc.rate.norm, in B/op.
 * - Boxing, string building, iterators, lambdas capturing values and varargs are common hidden allocations.
 * - The JIT's escape analysis can remove some allocations. Measure rather than guess.
 */
@State(Scope.Thread)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.NANOSECONDS)
public class Q5 {

    int id = 12_345;
    int quantity = 7;
    final StringBuilder builder = new StringBuilder(64);
    final Map<Integer, Integer> boxedCounts = new HashMap<>();
    final int[] arrayCounts = new int[2_000];
    int key = 1_000;

    @Setup
    public void prefill() {
        for (int k = 1_000; k < 2_000; k++) {
            boxedCounts.put(k, 0);               // all keys exist already: no new map entries during the run
        }
    }

    private int nextKey() {
        key = key == 1_999 ? 1_000 : key + 1;    // cycles 1000..1999 (outside the Integer cache)
        return key;
    }

    @Benchmark
    public String concat() {
        return "order " + id + " qty " + quantity;
    }

    @Benchmark
    public int reuseBuilder() {
        builder.setLength(0);
        builder.append("order ").append(id).append(" qty ").append(quantity);
        return builder.length();
    }

    @Benchmark
    public Integer boxedCount() {
        return boxedCounts.merge(nextKey(), 1, Integer::sum);
    }

    @Benchmark
    public int arrayCount() {
        return ++arrayCounts[nextKey()];
    }

    public static void main(String[] args) {
        Bench.run(Q5.class, o -> o.addProfiler(GCProfiler.class));
        // arrayCount    ~  1.5 ns/op   allocated=0 B/op
        // boxedCount    ~ 17 ns/op     allocated=32 B/op
        // concat        ~ 15 ns/op     allocated=64 B/op
        // reuseBuilder  ~ 22 ns/op     allocated=0 B/op
    }
}
