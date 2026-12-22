package algorithms.dynamicprogramming.examples;

import java.util.HashMap;
import java.util.Map;

/**
 * Dynamic programming (DP) = recursion without solving the same problem twice. It works when there are:
 *   OVERLAPPING SUBPROBLEMS   the same smaller problems come up again and again
 *   OPTIMAL SUBSTRUCTURE      the answer can be built from the answers to smaller problems
 *
 * MEMOISATION (top-down): the plain recursion, plus a cache. Easy to write, and only solves what's needed, but uses the call stack.
 * TABULATION (bottom-up): fill in a table from the smallest problem up (TabulationExample). No recursion, and you can often keep just
 * the last few values.
 *
 * Don't use computeIfAbsent for the cache: the recursive call would change the map in the middle of it, which throws
 * ConcurrentModificationException.
 */
public final class MemoisationExample {

    private static int calls;

    /** Tribonacci: the sum of the three before it. */
    static long tribonacci(int n, Map<Integer, Long> memo) {
        calls++;
        if (n < 3) {
            return n == 2 ? 1 : 0;
        }
        Long cached = memo.get(n);
        if (cached != null) {
            return cached;                                       // already solved
        }
        long result = tribonacci(n - 1, memo) + tribonacci(n - 2, memo) + tribonacci(n - 3, memo);
        memo.put(n, result);                                     // remember it before returning
        return result;
    }

    /** Two things change, so the key has both: the number of ways to pay `amount` using coins[index..]. */
    record State(int amount, int index) {
    }

    static long ways(int[] coins, int amount, int index, Map<State, Long> memo) {
        if (amount == 0) {
            return 1;
        }
        if (amount < 0 || index == coins.length) {
            return 0;
        }
        State state = new State(amount, index);
        Long cached = memo.get(state);
        if (cached != null) {
            return cached;
        }
        long result = ways(coins, amount - coins[index], index, memo)    // use this coin (again)
                + ways(coins, amount, index + 1, memo);                  // or move on to the next coin
        memo.put(state, result);
        return result;
    }

    public static void main(String[] args) {
        System.out.println(tribonacci(25, new HashMap<>()) + " in " + calls + " calls"); // 755476 in 70 calls: 2700421 without the memo
        System.out.println(ways(new int[] {1, 2, 5, 10, 20, 50, 100, 200}, 200, 0, new HashMap<>())); // 73682
    }
}
