package jmh.examples;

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
 * Wrong (result discarded) vs right (returned, or consumed by a Blackhole).
 */
@State(Scope.Thread)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.NANOSECONDS)
public class BlackholeExample {

    double value = 2.0;

    @Benchmark
    public void wrong() {
        Math.sqrt(value);                     // the JIT deletes this: measures nothing
    }

    @Benchmark
    public double rightReturn() {
        return Math.sqrt(value);
    }

    @Benchmark
    public void rightBlackhole(Blackhole bh) {
        bh.consume(Math.sqrt(value));
        bh.consume(Math.cbrt(value));
    }

    public static void main(String[] args) {
        Bench.run(BlackholeExample.class);
    }
}
