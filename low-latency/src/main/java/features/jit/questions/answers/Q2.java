package features.jit.questions.answers;

import java.util.List;
import support.Jvm;

/**
 * Q2: Inlining.
 *
 * INLINING replaces a method call with the body of the called method. Saving the call itself (a few
 * nanoseconds) is the small win. The big win: the caller and callee become ONE piece of code, so the JIT
 * can optimise across them: constant folding, removing null checks it has already done, escape analysis
 * (Q4), vectorising loops (Q6). Almost every other optimisation depends on inlining first, which is why
 * it's called "the mother of all optimisations".
 *
 * The main limits (C2, defaults):
 * - MaxInlineSize = 35 bytes of bytecode: methods this small are always inlined.
 * - FreqInlineSize = 325 bytes: the limit for HOT methods (called often).
 * - Bigger methods: "too big" / "hot method too big". Also: MaxInlineLevel (15 nested calls), recursion,
 *   and call sites with too many receiver types (Q3).
 * So: keep hot methods SMALL. Split rarely used paths (error handling, logging) out into separate methods,
 * so that the hot part fits.
 *
 * -XX:+UnlockDiagnosticVMOptions -XX:+PrintInlining prints the inlining tree of each compilation. Here:
 * total() -> price() -> discount() are tiny and inlined; huge() is ~2,000 bytes of bytecode and isn't.
 *
 * Remember:
 * - Inlining enables nearly all other optimisations.
 * - Small methods are free: ~35 bytes always inline, hot ones up to 325 bytes.
 * - Keep hot paths small: move rare/slow code to separate methods.
 */
public final class Q2 {

    static int discount(int price) {
        return price > 100 ? price - 5 : price;
    }

    static int price(int base) {
        return discount(base * 2);
    }

    /** A large method: well over the 325-byte limit for hot methods. */
    static int huge(int x) {
        int r = x;
        r = r * 31 + 1; r = r * 31 + 2; r = r * 31 + 3; r = r * 31 + 4; r = r * 31 + 5; r = r * 31 + 6;
        r = r * 31 + 7; r = r * 31 + 8; r = r * 31 + 9; r = r * 31 + 10; r = r * 31 + 11; r = r * 31 + 12;
        r = r * 31 + 13; r = r * 31 + 14; r = r * 31 + 15; r = r * 31 + 16; r = r * 31 + 17; r = r * 31 + 18;
        r = r * 31 + 19; r = r * 31 + 20; r = r * 31 + 21; r = r * 31 + 22; r = r * 31 + 23; r = r * 31 + 24;
        r = r * 31 + 25; r = r * 31 + 26; r = r * 31 + 27; r = r * 31 + 28; r = r * 31 + 29; r = r * 31 + 30;
        r = r ^ (r >>> 7); r = r ^ (r >>> 9); r = r ^ (r >>> 11); r = r ^ (r >>> 13); r = r ^ (r >>> 15);
        r = r * 17 + 1; r = r * 17 + 2; r = r * 17 + 3; r = r * 17 + 4; r = r * 17 + 5; r = r * 17 + 6;
        r = r * 17 + 7; r = r * 17 + 8; r = r * 17 + 9; r = r * 17 + 10; r = r * 17 + 11; r = r * 17 + 12;
        r = r * 17 + 13; r = r * 17 + 14; r = r * 17 + 15; r = r * 17 + 16; r = r * 17 + 17; r = r * 17 + 18;
        r = r * 17 + 19; r = r * 17 + 20; r = r * 17 + 21; r = r * 17 + 22; r = r * 17 + 23; r = r * 17 + 24;
        r = r ^ (r >>> 3); r = r ^ (r >>> 5); r = r ^ (r >>> 7); r = r ^ (r >>> 11); r = r ^ (r >>> 13);
        r = r * 13 + 1; r = r * 13 + 2; r = r * 13 + 3; r = r * 13 + 4; r = r * 13 + 5; r = r * 13 + 6;
        r = r * 13 + 7; r = r * 13 + 8; r = r * 13 + 9; r = r * 13 + 10; r = r * 13 + 11; r = r * 13 + 12;
        r = r * 13 + 13; r = r * 13 + 14; r = r * 13 + 15; r = r * 13 + 16; r = r * 13 + 17; r = r * 13 + 18;
        r = r * 13 + 19; r = r * 13 + 20; r = r * 13 + 21; r = r * 13 + 22; r = r * 13 + 23; r = r * 13 + 24;
        return r;
    }

    static long total(int i) {
        return price(i) + huge(i);
    }

    public static void main(String[] args) {
        if (args.length > 0) {                                  // the child JVM
            long sum = 0;
            for (int i = 0; i < 200_000; i++) {
                sum += total(i);
            }
            System.out.println("child done: " + sum);
            return;
        }
        List<String> output = Jvm.runAndCapture(Q2.class,
                List.of("-XX:+UnlockDiagnosticVMOptions", "-XX:+PrintInlining", "-XX:+PrintCompilation"), "child");
        output.stream()
                .filter(line -> line.contains("Q2::") && (line.contains("inline") || line.contains("too big")))
                .map(String::strip)
                .distinct()
                .forEach(System.out::println);
        // @ 1   ...Q2::price (7 bytes)      inline (hot)
        // @ 3   ...Q2::discount (14 bytes)  inline (hot)
        // @ 5   ...Q2::huge (681 bytes)     hot method too big      <- NOT inlined: stays a real call
        // @ 17  ...Q2::total (11 bytes)     inline (hot)            (into the loop in main)
        // (each appears twice: once for the C1 compilation, and "(hot)" for C2)
    }
}
