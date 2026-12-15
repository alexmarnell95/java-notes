package jmh.questions.answers;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.concurrent.TimeUnit;
import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Level;
import org.openjdk.jmh.annotations.Mode;
import org.openjdk.jmh.annotations.OutputTimeUnit;
import org.openjdk.jmh.annotations.Param;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.Setup;
import org.openjdk.jmh.annotations.State;
import support.Bench;

/**
 * Q3: @State, @Setup and @Param.
 *
 * @State marks a class whose fields hold the benchmark's INPUT. JMH creates it, and passes it in (or
 * uses the benchmark class itself, as here). Inputs then come from fields the JIT can't treat as
 * constants (Q4).
 *   Scope.Thread     each benchmark thread gets its own instance (no sharing)
 *   Scope.Benchmark  one instance SHARED by all threads (to measure contention, Q6)
 *   Scope.Group      shared within a @Group of threads
 *
 * @Setup and @TearDown run outside the measured time, at a chosen Level:
 *   Level.Trial      once per fork (the default). Build the data here.
 *   Level.Iteration  before each iteration
 *   Level.Invocation before EVERY call. Avoid it: its own overhead distorts calls shorter than about
 *                    a millisecond.
 *
 * @Param({"100", "100000"}) runs the whole benchmark once per value, so you see how cost GROWS with size.
 *
 * Results: ArrayList is much faster to iterate. Its elements' references sit next to each other in one
 * array, which the CPU prefetches well. LinkedList hops between nodes scattered across the heap (cache
 * misses, see low-latency/cpucaches). The gap widens when the data no longer fits in the CPU caches.
 *
 * Remember:
 * - Inputs in @State fields, built in @Setup(Level.Trial).
 * - @Param to measure at several sizes. Small and large inputs often behave very differently.
 * - LinkedList is almost never the faster choice, even for iteration.
 */
@State(Scope.Benchmark)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.MICROSECONDS)
public class Q3 {

    @Param({"100", "100000"})
    int size;

    List<Integer> arrayList;
    List<Integer> linkedList;

    @Setup(Level.Trial)
    public void fill() {
        arrayList = new ArrayList<>();
        linkedList = new LinkedList<>();
        for (int i = 0; i < size; i++) {
            arrayList.add(i);
            linkedList.add(i);
        }
    }

    @Benchmark
    public long sumArrayList() {
        long sum = 0;
        for (int value : arrayList) {
            sum += value;
        }
        return sum;
    }

    @Benchmark
    public long sumLinkedList() {
        long sum = 0;
        for (int value : linkedList) {
            sum += value;
        }
        return sum;
    }

    public static void main(String[] args) {
        Bench.run(Q3.class);
        // sumArrayList   size=100      ~ 0.06 us/op
        // sumArrayList   size=100000   ~ 85 us/op
        // sumLinkedList  size=100      ~ 0.14 us/op   about 2x slower
        // sumLinkedList  size=100000   ~ 360 us/op    about 4x slower: the gap grows with size
    }
}
