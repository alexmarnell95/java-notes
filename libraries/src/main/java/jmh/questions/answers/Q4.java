package jmh.questions.answers;

import java.util.concurrent.TimeUnit;
import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Mode;
import org.openjdk.jmh.annotations.OutputTimeUnit;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.State;
import org.openjdk.jmh.infra.Blackhole;
import support.Bench;

/**
 * Q4: Dead code, constant folding and Blackhole.
 *
 * DEAD CODE ELIMINATION: if a result is never used, and computing it has no side effects, the JIT
 * deletes the computation. deadCode() then measures an empty method, the same as baseline().
 * CONSTANT FOLDING: if the input is a compile-time constant, the JIT can compute the answer once, while
 * compiling, and just return it. constantFolded() measures returning a number.
 *
 * Fixes:
 * - RETURN the result. JMH consumes returned values, so the work can't be removed.
 * - For several results, pass a Blackhole parameter and call bh.consume(x) on each.
 * - Read inputs from @State FIELDS (not final, not static final constants), so the JIT can't
 *   precompute them.
 *
 * baseline() (an empty method) shows the cost of the harness itself, around 0.3-1 ns. Any result that
 * close to it means you've measured nothing.
 *
 * What the JIT removes depends on the code and the JVM. Pure arithmetic like this is easy to remove.
 * Some library calls (Math.log, for example, which calls a runtime routine) happen not to be removed on
 * a given JVM. So a broken benchmark can LOOK fine today and break after a JVM upgrade. Always return
 * or consume results, even when it seems unnecessary.
 *
 * Remember:
 * - Always return the result or consume it in a Blackhole.
 * - Inputs from non-final @State fields.
 * - A result that's "too good" (under a nanosecond, or the same as an empty method) is a broken benchmark.
 */
@State(Scope.Thread)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.NANOSECONDS)
public class Q4 {

    static final double CONSTANT = 3.0;
    double x = 3.0;                           // a field: the JIT must read it

    static double distance(double a) {
        return Math.sqrt(a * a + 4.0) + Math.sqrt(a * a + 9.0) + Math.sqrt(a * a + 16.0);
    }

    @Benchmark
    public void baseline() {
        // nothing: the cost of calling a benchmark method
    }

    @Benchmark
    public void deadCode() {
        distance(x);                           // result unused: removed by the JIT
    }

    @Benchmark
    public double constantFolded() {
        return distance(CONSTANT);             // constant input: computed while compiling
    }

    @Benchmark
    public double returned() {
        return distance(x);                    // correct
    }

    @Benchmark
    public void blackhole(Blackhole bh) {
        bh.consume(distance(x));               // correct, and works for several values
        bh.consume(distance(x + 1));
    }

    public static void main(String[] args) {
        Bench.run(Q4.class);
        // baseline        ~ 0.4 ns/op
        // deadCode        ~ the same as baseline: nothing measured!
        // constantFolded  ~ the same as baseline: nothing measured!
        // returned        ~ several ns/op: the real cost
        // blackhole       ~ about twice returned (two calls)
    }
}
