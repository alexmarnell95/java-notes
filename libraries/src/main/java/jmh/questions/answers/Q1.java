package jmh.questions.answers;

import java.util.concurrent.TimeUnit;
import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Fork;
import org.openjdk.jmh.annotations.Measurement;
import org.openjdk.jmh.annotations.Mode;
import org.openjdk.jmh.annotations.OutputTimeUnit;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.State;
import org.openjdk.jmh.annotations.Warmup;
import support.Bench;

/**
 * Q1: Why benchmarking is hard, and a first benchmark.
 *
 * The first runs are slow because the JVM starts by INTERPRETING bytecode. Only after a method has
 * run many times does the JIT compiler turn it into optimised machine code (see jvm). A timing loop
 * that includes those early runs measures the interpreter, not the code you'll run in production.
 *
 * Other traps in hand-written timing loops:
 * - DEAD CODE ELIMINATION: an unused result lets the JIT delete the work entirely (Q4).
 * - CONSTANT FOLDING: inputs the JIT can see are constant get computed once, at compile time (Q4).
 * - Loop optimisations: unrolling or hoisting work out of the loop changes what's measured.
 * - GC pauses, CPU frequency scaling and other processes add noise. One run proves nothing.
 * - Profile pollution: benchmarking A then B in one JVM lets A's profile affect how B is compiled.
 *
 * JMH (Java Microbenchmark Harness, by the OpenJDK team) handles these. It runs WARM-UP iterations
 * before measuring, FORKS a fresh JVM for each benchmark, repeats the measurement, and reports an
 * error margin. You write the code to measure in a @Benchmark method, and JMH generates the timing loop.
 *
 * Remember:
 * - Never trust System.nanoTime() loops for small, fast code. Use JMH.
 * - @Benchmark methods are public, in a public non-final class. @Warmup, @Measurement and @Fork control the run.
 * - Look at the ERROR (±) as well as the score. Overlapping ranges mean "no real difference".
 */
@State(Scope.Thread)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.NANOSECONDS)
@Warmup(iterations = 5, time = 1)
@Measurement(iterations = 5, time = 1)
@Fork(2)
public class Q1 {

    int id = 42;
    String name = "alice";

    @Benchmark
    public String format() {
        return String.format("user-%d-%s", id, name);
    }

    @Benchmark
    public String concat() {
        return "user-" + id + "-" + name;
    }

    static long work() {
        long total = 0;
        for (int i = 0; i < 20_000; i++) {
            total += Integer.toString(i).hashCode();
        }
        return total;
    }

    public static void main(String[] args) {
        System.out.println("hand-written timing of the same method, 10 runs:");
        long sink = 0;
        for (int run = 1; run <= 10; run++) {
            long start = System.nanoTime();
            sink += work();
            System.out.printf("  run %2d: %,7d us%n", run, (System.nanoTime() - start) / 1_000);
        }
        System.out.println("  (ignore: " + sink + ")");
        // run 1 is several times slower than run 10: the interpreter, then the JIT compilers kick in

        System.out.println("JMH:");
        Bench.run(Q1.class);
        // concat    avgt  ~ 15 ns/op
        // format    avgt  ~ 150 ns/op   (String.format parses the pattern every time)
        // the quick settings give wide error margins (+-): use -Dbench.full=true for tight ones
    }
}
