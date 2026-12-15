package features.jit.questions.answers;

import java.util.List;
import support.Jvm;

/**
 * Q1: Watching the JIT: -XX:+PrintCompilation.
 *
 * -XX:+PrintCompilation prints a line every time a method is compiled (or its compiled code is thrown
 * away). A line looks like:
 *     timestamp(ms)  compile-id  flags  tier  method (bytecode size)  [extra]
 *        212          517       %      3     Q1::hotLoop @ 5 (31 bytes)
 * FLAGS: % = OSR (on-stack replacement: a long-running LOOP was compiled and the running interpreted
 *          frame jumped into it, "@ 5" is the bytecode index of the loop), s = synchronized,
 *          ! = has exception handlers, n = native wrapper.
 * TIERS: 0 interpreter, 1-3 C1 (3 = with full profiling), 4 = C2. Normal path: 0 -> 3 -> 4.
 * "made not entrant": that compiled version must not be entered any more. Either a better version
 * replaced it (normal: tier 3 is retired once tier 4 is ready), or an assumption broke (Q5).
 *
 * The child JVM here calls square() ~100,000 times, and runs a long loop in hotLoop() once. Its output is
 * filtered to the lines about those two methods (the full output lists thousands of JDK methods too).
 *
 * Remember:
 * - -XX:+PrintCompilation: one line per compilation. Tier 3 = C1 with profiling, tier 4 = C2.
 * - % = OSR: a hot loop compiled while it's running.
 * - "made not entrant" = compiled code retired: replaced (normal) or deoptimised (Q5).
 */
public final class Q1 {

    static int square(int x) {
        return x * x;
    }

    static long hotLoop() {
        long total = 0;
        for (int i = 0; i < 50_000_000; i++) {
            total += i % 7;
        }
        return total;
    }

    public static void main(String[] args) {
        if (args.length > 0) {                                  // the child JVM
            long sum = 0;
            for (int i = 0; i < 100_000; i++) {
                sum += square(i);
            }
            System.out.println("child done: " + (sum + hotLoop()));
            return;
        }
        List<String> output = Jvm.runAndCapture(Q1.class, List.of("-XX:+PrintCompilation"), "child");
        output.stream()
                .filter(line -> line.contains("Q1::square") || line.contains("Q1::hotLoop") || line.contains("child done"))
                .forEach(System.out::println);
        // 44   68       3   ...Q1::square (4 bytes)                       tier 3: C1 with profiling
        // 44   69       4   ...Q1::square (4 bytes)                       tier 4: C2
        // 44   68       3   ...Q1::square (4 bytes)   made not entrant    the C1 version is retired
        // 46   72 %     4   ...Q1::hotLoop @ 4 (26 bytes)                 OSR: the loop, compiled while running
        // 107  72 %     4   ...Q1::hotLoop @ 4 (26 bytes)   made not entrant   (the loop finished)
        // child done: 18103653627373
    }
}
