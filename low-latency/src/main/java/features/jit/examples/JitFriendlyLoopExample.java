package features.jit.examples;

/**
 * The shape of loop the JIT optimises best: a counted int loop over a primitive array, with a small,
 * branch-free body. C2 removes the bounds checks, unrolls it and uses SIMD instructions.
 */
public final class JitFriendlyLoopExample {

    static long sumOfSquares(int[] values) {
        long total = 0;
        for (int i = 0; i < values.length; i++) {   // counted loop, int index, array length as the limit
            total += (long) values[i] * values[i];  // no calls, no branches
        }
        return total;
    }

    public static void main(String[] args) {
        System.out.println(sumOfSquares(new int[] {1, 2, 3, 4}));   // 30
    }
}
