package jmh.questions.answers;

import java.util.Arrays;
import java.util.Random;
import java.util.concurrent.TimeUnit;
import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.Mode;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.Setup;
import org.openjdk.jmh.annotations.State;
import support.Bench;

/**
 * Q2: Benchmark modes: throughput, average time and percentiles.
 *
 *   Throughput      operations per unit of time (ops/s). "How much work per second?"
 *   AverageTime     time per operation (s/op), the inverse of throughput
 *   SampleTime      samples individual call times, giving a DISTRIBUTION: p50, p99, p99.9, max
 *   SingleShotTime  one call per iteration, with no warm-up loop. Cold-start or batch jobs.
 * Set the mode with @BenchmarkMode and the unit with @OutputTimeUnit (here, through Bench's options).
 *
 * Why percentiles: an average hides the slow calls. If 99 calls take 1 µs and 1 takes 1 ms, the
 * average is about 11 µs, which describes NONE of the calls. A trading system (or a web page making 100
 * backend calls) cares about the slowest 1% or 0.1%, because those are the ones customers notice and
 * the ones that lose trades. "p99 = 30 µs" means 99% of calls took 30 µs or less.
 *
 * Remember:
 * - Throughput and average time are two views of the same thing. Percentiles show what averages hide.
 * - Low-latency teams quote p99, p99.9 and max, never just the mean (see hdrhistogram).
 */
@State(Scope.Thread)
public class Q2 {

    int[] data;

    @Setup
    public void createData() {
        data = new Random(1).ints(1_000).toArray();
    }

    @Benchmark
    public int[] sortCopy() {
        int[] copy = data.clone();
        Arrays.sort(copy);
        return copy;
    }

    public static void main(String[] args) {
        Bench.run(Q2.class, o -> o.mode(Mode.Throughput).timeUnit(TimeUnit.MILLISECONDS));
        // sortCopy  thrpt   ~ 50 ops/ms
        Bench.run(Q2.class, o -> o.mode(Mode.AverageTime).timeUnit(TimeUnit.MICROSECONDS));
        // sortCopy  avgt    ~ 19 us/op           (1000 / 52 ops per ms)
        Bench.run(Q2.class, o -> o.mode(Mode.SampleTime).timeUnit(TimeUnit.MICROSECONDS));
        // sortCopy  sample  ~ 19 us/op  p50=18.5 p99=34 p99.9=93 max=1,024
        //   the mean is the same, but the slowest calls are 5 to 50 times slower than the median
    }
}
