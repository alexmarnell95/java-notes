package algorithms.dynamicprogramming.questions.answers;

/**
 * Q2: Bottom-up tabulation: climbing stairs.
 *
 * STATE: ways[i] = the number of ways to reach step i.
 * RECURRENCE: the last move onto step i was either a 1-step (from i - 1) or a 2-step (from i - 2), so
 *   ways[i] = ways[i - 1] + ways[i - 2]. (It's Fibonacci again.)
 * BASE CASES: ways[0] = 1 (one way to stand still), ways[1] = 1.
 * Fill the table from 2 up to n: O(n) time.
 * Each entry only needs the previous TWO, so keep two variables instead of an array: O(1) space.
 *
 * Remember:
 * - "How many ways to reach X" = the sum of the ways to reach each state that can step into X.
 * - If dp[i] only uses the last few entries, replace the table with that many variables.
 */
public final class Q2 {

    static long waysTable(int n) {
        long[] ways = new long[n + 1];
        ways[0] = 1;
        if (n >= 1) {
            ways[1] = 1;
        }
        for (int i = 2; i <= n; i++) {
            ways[i] = ways[i - 1] + ways[i - 2];
        }
        return ways[n];
    }

    static long waysConstantSpace(int n) {
        long twoBack = 1;
        long oneBack = 1;
        for (int i = 2; i <= n; i++) {
            long current = oneBack + twoBack;
            twoBack = oneBack;
            oneBack = current;
        }
        return oneBack;
    }

    public static void main(String[] args) {
        for (int n : new int[] {1, 2, 3, 4, 5, 10, 50}) {
            System.out.println(n + " stairs: " + waysTable(n) + " ways (" + waysConstantSpace(n) + ")");
        }
        // 1, 2, 3, 5, 8, 89, 20365011074
    }
}
