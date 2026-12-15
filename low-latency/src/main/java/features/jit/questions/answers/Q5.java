package features.jit.questions.answers;

import java.util.List;
import support.Jvm;

/**
 * Q5: Deoptimisation: when compiled code is thrown away.
 *
 * C2 compiles SPECULATIVELY, based on what it has seen so far:
 * - "this call site only ever sees Euro" -> inline Euro's method behind a type check (Q3)
 * - "this branch has never been taken" -> don't even compile it; put an UNCOMMON TRAP there
 * - "this class has no subclasses yet" -> treat its methods as final (class hierarchy analysis)
 * - "this value has never been null" -> no null-handling path
 * If the assumption breaks (a new type arrives, the branch is taken, a subclass is loaded), the compiled
 * code hits the trap: the thread falls back to the INTERPRETER for that method ("made not entrant" in
 * PrintCompilation), the profile is updated, and the method is recompiled later, more generally.
 *
 * The cost: a sudden slowdown, in the middle of the day, the first time an unusual path is used (the
 * first odd order type, the first error). Here: convert() is warmed with Euro only. A Dollar then arrives:
 * the compiled code is thrown away, and the next calls are slow until it's recompiled.
 *
 * Remember:
 * - The JIT optimises for what it has SEEN. New types, branches or subclasses can trigger deoptimisation.
 * - Deopt = back to the interpreter, then recompile: a latency spike.
 * - Warm up with REALISTIC traffic, including the rarer paths, so they're compiled in from the start.
 */
public final class Q5 {

    interface Currency {
        double toGbp(double amount);
    }

    static final class Euro implements Currency {
        public double toGbp(double amount) {
            return amount * 0.85;
        }
    }

    static final class Dollar implements Currency {
        public double toGbp(double amount) {
            return amount * 0.79;
        }
    }

    static double convert(Currency currency, double[] amounts) {
        double total = 0;
        for (double amount : amounts) {
            total += currency.toGbp(amount);
        }
        return total;
    }

    static void child() {
        java.lang.management.RuntimeMXBean runtime = java.lang.management.ManagementFactory.getRuntimeMXBean();
        StringBuilder report = new StringBuilder();     // printed at the END, so the JIT's output can't interleave with it
        double[] amounts = new double[1_000];
        java.util.Arrays.fill(amounts, 10);
        Currency euro = new Euro();
        double sink = 0;
        for (int i = 0; i < 50_000; i++) {
            sink += convert(euro, amounts);                       // warm up with Euro only
        }
        long warmStart = System.nanoTime();
        sink += convert(euro, amounts);
        report.append(String.format("CHILD warmed-up Euro call: %,d ns%n", System.nanoTime() - warmStart));
        report.append(String.format("CHILD the first Dollar arrives at %d ms (JVM uptime)%n", runtime.getUptime()));
        Currency dollar = new Dollar();
        for (int i = 0; i < 6; i++) {
            long start = System.nanoTime();
            sink += convert(i == 0 ? dollar : euro, amounts);
            report.append(String.format("CHILD then call %d (%s): %,d ns%n", i + 1, i == 0 ? "Dollar" : "Euro", System.nanoTime() - start));
        }
        System.out.print(report);
        System.out.println("CHILD done" + (sink > 0 ? "" : "!"));
    }

    public static void main(String[] args) {
        if (args.length > 0) {
            child();
            return;
        }
        List<String> output = Jvm.runAndCapture(Q5.class, List.of("-XX:+PrintCompilation"), "child");
        System.out.println("PrintCompilation lines for convert() (the first number is the JVM uptime in ms):");
        output.stream().filter(line -> line.contains("Q5::convert")).forEach(line -> System.out.println("    " + line.strip()));
        output.stream().filter(line -> line.startsWith("CHILD") && !line.contains("done"))
                .forEach(line -> System.out.println(line.substring(6)));
        // PrintCompilation lines for convert():
        //     66   141     3   ...Q5::convert (46 bytes)                        C1
        //     71   143     4   ...Q5::convert (46 bytes)                        C2, assuming only Euro
        //     141  143     4   ...Q5::convert (46 bytes)   made not entrant     <- right after the Dollar arrives
        // warmed-up Euro call: 2,800 ns
        // the first Dollar arrives at 140 ms (JVM uptime)
        // then call 1 (Dollar): 106,700 ns   (deoptimised, then interpreted)
        // then calls 2-6 (Euro): 6,700-24,800 ns   (2-9 times slower than before, until it's recompiled)
    }
}
