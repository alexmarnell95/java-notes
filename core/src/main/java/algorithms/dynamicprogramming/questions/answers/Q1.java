package algorithms.dynamicprogramming.questions.answers;

import java.util.HashMap;
import java.util.Map;

/**
 * Q1: What dynamic programming is: memoised Fibonacci.
 *
 * DP applies when a problem has:
 * - OVERLAPPING SUBPROBLEMS: the same smaller problem is solved again and again (fib(3) inside both
 *   fib(5) and fib(4)).
 * - OPTIMAL SUBSTRUCTURE: the answer is built from the answers to smaller problems.
 * Solve each subproblem ONCE and store the result. Exponential time becomes polynomial.
 *
 * MEMOISATION (top-down): keep the natural recursion, but check a cache first and store results.
 *   It's easy to write from the recurrence, and only computes the subproblems actually needed.
 *   Deep recursion can overflow the stack.
 * TABULATION (bottom-up): fill a table from the smallest subproblems upwards in a loop (Q2). No
 *   recursion, often faster, and the table can often shrink to a few variables.
 *
 * Remember:
 * - DP = recursion + caching. Spot it by drawing the call tree and seeing repeated nodes.
 * - The recipe: 1) define the state ("dp[i] = ..."), 2) write the recurrence, 3) give the base cases,
 *   4) choose top-down or bottom-up.
 */
public final class Q1 {

    private static long calls;

    static long fibMemo(int n, Map<Integer, Long> memo) {
        calls++;
        if (n < 2) {
            return n;
        }
        Long cached = memo.get(n);
        if (cached != null) {
            return cached;
        }
        long result = fibMemo(n - 1, memo) + fibMemo(n - 2, memo);
        memo.put(n, result);
        return result;
    }

    public static void main(String[] args) {
        long result = fibMemo(30, new HashMap<>());
        System.out.println("memoised fib(30) = " + result + " using " + calls + " calls");  // 832040 using 59 calls
        System.out.println("(the naive version in recursion Q3 makes 2,692,537 calls)");
        calls = 0;
        System.out.println("memoised fib(90) = " + fibMemo(90, new HashMap<>()) + " using " + calls + " calls");
    }
}
