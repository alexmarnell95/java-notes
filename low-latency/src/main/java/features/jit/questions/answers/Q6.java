package features.jit.questions.answers;

import java.util.List;
import support.Jvm;

/**
 * Q6: Putting it together: loops, bounds checks and SIMD.
 *
 * C2 does a lot to simple COUNTED loops (for (int i = 0; i < a.length; i++)):
 * - RANGE-CHECK ELIMINATION: Java must check every a[i] is in bounds. When the loop's limits prove
 *   i stays within the array, the check moves out of the loop (done once, not a million times).
 * - LOOP UNROLLING: several iterations per pass, to cut the loop overhead.
 * - AUTO-VECTORISATION ("SuperWord"): uses SIMD instructions (SSE/AVX) to process 4, 8 or 16 ints in ONE
 *   instruction.
 *
 * Here: out[i] = a[i] * 3 + b[i] over 10,000-element int[]s (all three fit in L1/L2), in child JVMs with
 * and without -XX:-UseSuperWord. Element-by-element loops like this vectorise reliably. Loops that
 * ACCUMULATE into one variable (a plain sum, a "reduction") are vectorised less often: C2 may decide it
 * isn't worth it, so don't count on it.
 *
 * Writing loops the JIT optimises well:
 * - Simple counted loops with an int index over arrays. Primitive arrays, not boxed collections.
 * - No method calls that can't be inlined inside the loop (Q2, Q3), and no exceptions.
 * - Straight-line bodies: no early exits or complicated branches inside (they block vectorisation).
 * - For explicit SIMD, the incubating Vector API (jdk.incubator.vector) gives you full control.
 *
 * Remember:
 * - C2 removes bounds checks, unrolls and vectorises simple counted loops over primitive arrays.
 * - SIMD can make simple array loops several times faster: keep hot loops simple so it can kick in.
 * - Check with a benchmark: small changes to a loop can switch these optimisations off.
 */
public final class Q6 {

    static void multiplyAdd(int[] a, int[] b, int[] out) {
        for (int i = 0; i < out.length; i++) {
            out[i] = a[i] * 3 + b[i];
        }
    }

    public static void main(String[] args) {
        if (args.length > 0) {
            int n = 10_000;
            int[] a = new int[n];
            int[] b = new int[n];
            int[] out = new int[n];
            java.util.Arrays.fill(a, 2);
            java.util.Arrays.fill(b, 5);
            for (int i = 0; i < 50_000; i++) {
                multiplyAdd(a, b, out);                              // warm up
            }
            long best = Long.MAX_VALUE;
            for (int run = 0; run < 20_000; run++) {
                long start = System.nanoTime();
                multiplyAdd(a, b, out);
                best = Math.min(best, System.nanoTime() - start);
            }
            System.out.printf("%,d ns per 10,000 elements (%.2f ns per element), out[0] = %d%n", best, best / (double) n, out[0]);
            return;
        }
        List<String> on = Jvm.runAndCapture(Q6.class, List.of(), "child");
        List<String> off = Jvm.runAndCapture(Q6.class, List.of("-XX:-UseSuperWord"), "child");
        System.out.println("vectorised (default):  " + on.get(on.size() - 1));
        System.out.println("-XX:-UseSuperWord:     " + off.get(off.size() - 1));
        // vectorised (default):  1,100 ns per 10,000 elements (0.11 ns per element), out[0] = 11
        // -XX:-UseSuperWord:     3,800 ns per 10,000 elements (0.38 ns per element), out[0] = 11
        // (about 3.5 times faster with SIMD)
    }
}
