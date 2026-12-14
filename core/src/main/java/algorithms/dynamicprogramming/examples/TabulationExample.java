package algorithms.dynamicprogramming.examples;

/**
 * Bottom-up DP: fill a table from the smallest subproblem up. Here: the longest increasing subsequence length.
 */
public final class TabulationExample {

    static int longestIncreasingSubsequence(int[] values) {
        int[] best = new int[values.length];    // best[i] = LIS length ending at i
        int overall = 0;
        for (int i = 0; i < values.length; i++) {
            best[i] = 1;                         // base: the element on its own
            for (int j = 0; j < i; j++) {
                if (values[j] < values[i]) {
                    best[i] = Math.max(best[i], best[j] + 1);
                }
            }
            overall = Math.max(overall, best[i]);
        }
        return overall;
    }

    public static void main(String[] args) {
        System.out.println(longestIncreasingSubsequence(new int[] {10, 9, 2, 5, 3, 7, 101, 18})); // 4 (2, 3, 7, 18)
    }
}
