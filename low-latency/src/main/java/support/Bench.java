package support;

import java.util.Collection;
import java.util.Locale;
import java.util.function.UnaryOperator;
import java.util.regex.Pattern;
import org.openjdk.jmh.infra.BenchmarkParams;
import org.openjdk.jmh.results.Result;
import org.openjdk.jmh.results.RunResult;
import org.openjdk.jmh.runner.Runner;
import org.openjdk.jmh.runner.RunnerException;
import org.openjdk.jmh.runner.options.ChainedOptionsBuilder;
import org.openjdk.jmh.runner.options.OptionsBuilder;
import org.openjdk.jmh.runner.options.TimeValue;
import org.openjdk.jmh.runner.options.VerboseMode;
import org.openjdk.jmh.util.Statistics;

/**
 * Runs the JMH benchmarks in one class from a main method, and prints a compact results table.
 *
 * By default it uses QUICK settings so the answers run in seconds: 1 fork, 2 warm-up and 3 measured
 * iterations of 200 ms each. The numbers are rough but show the differences. Pass -Dbench.full=true
 * to use the class's own @Warmup/@Measurement/@Fork annotations (or JMH's defaults, several minutes per
 * benchmark) for numbers you'd trust.
 *
 * Usage:
 *   Bench.run(MyBenchmark.class);
 *   Bench.run(MyBenchmark.class, options -> options.mode(Mode.SampleTime).addProfiler(GCProfiler.class));
 *
 * In a real project you'd usually use the JMH Gradle plugin, or build a benchmarks jar and run
 * java -jar benchmarks.jar. (A copy of libraries' support.Bench: see libraries/jmh for how JMH works.)
 */
public final class Bench {

    private Bench() {
    }

    public static Collection<RunResult> run(Class<?> benchmarkClass) {
        return run(benchmarkClass, UnaryOperator.identity());
    }

    public static Collection<RunResult> run(Class<?> benchmarkClass, UnaryOperator<ChainedOptionsBuilder> customise) {
        ChainedOptionsBuilder options = new OptionsBuilder()
                .include("^" + Pattern.quote(benchmarkClass.getName()) + "\\.")
                .verbosity(VerboseMode.SILENT)
                .shouldFailOnError(true);
        if (!Boolean.getBoolean("bench.full")) {
            options = options
                    .forks(1)
                    .warmupIterations(2).warmupTime(TimeValue.milliseconds(200))
                    .measurementIterations(3).measurementTime(TimeValue.milliseconds(200));
        }
        options = customise.apply(options);
        try {
            Collection<RunResult> results = new Runner(options.build()).run();
            print(results);
            return results;
        } catch (RunnerException e) {
            throw new IllegalStateException("benchmark run failed", e);
        }
    }

    /** Prints one line per benchmark: name, parameters, threads, mode, score, error and units. */
    public static void print(Collection<RunResult> results) {
        int nameWidth = 24;
        int paramWidth = 16;
        for (RunResult result : results) {
            nameWidth = Math.max(nameWidth, name(result.getParams()).length());
            paramWidth = Math.max(paramWidth, paramText(result.getParams()).length());
        }
        String columns = "%-" + nameWidth + "s %-" + paramWidth + "s";
        System.out.printf(columns + " %3s %-6s %12s %10s  %-10s%n", "Benchmark", "Params", "Thr", "Mode", "Score", "Error", "Units");
        for (RunResult result : results) {
            BenchmarkParams params = result.getParams();
            Result<?> primary = result.getPrimaryResult();
            System.out.printf(Locale.ROOT, columns + " %3d %-6s %12s %10s  %-10s%s%n",
                    name(params), paramText(params), params.getThreads(), params.getMode().shortLabel(),
                    format(primary.getScore()), "+-" + format(primary.getScoreError()), primary.getScoreUnit(),
                    extras(result));
        }
    }

    private static String name(BenchmarkParams params) {
        return params.getBenchmark().substring(params.getBenchmark().lastIndexOf('.') + 1);
    }

    private static String paramText(BenchmarkParams params) {
        StringBuilder text = new StringBuilder();
        for (String key : params.getParamsKeys()) {
            text.append(text.isEmpty() ? "" : ",").append(key).append('=').append(params.getParam(key));
        }
        return text.toString();
    }

    private static String extras(RunResult result) {
        StringBuilder extra = new StringBuilder();
        if (result.getParams().getMode() == org.openjdk.jmh.annotations.Mode.SampleTime) {
            Statistics stats = result.getPrimaryResult().getStatistics();
            extra.append(String.format(Locale.ROOT, "  p50=%s p99=%s p99.9=%s max=%s",
                    format(stats.getPercentile(50)), format(stats.getPercentile(99)),
                    format(stats.getPercentile(99.9)), format(stats.getMax())));
        }
        for (String key : result.getSecondaryResults().keySet()) {
            if (key.endsWith("gc.alloc.rate.norm")) {
                extra.append(String.format(Locale.ROOT, "  allocated=%s B/op", format(result.getSecondaryResults().get(key).getScore())));
            }
        }
        return extra.toString();
    }

    private static String format(double value) {
        if (Double.isNaN(value)) {
            return "-";
        }
        double abs = Math.abs(value);
        if (abs >= 100) {
            return String.format(Locale.ROOT, "%,.0f", value);
        }
        if (abs >= 1) {
            return String.format(Locale.ROOT, "%.2f", value);
        }
        return String.format(Locale.ROOT, "%.3f", value);
    }
}
