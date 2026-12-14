package algorithms.dynamicprogramming.examples;

import java.util.HashMap;
import java.util.Map;

/**
 * Top-down DP: the plain recursion plus a cache. Here: the number of ways to make change for an amount.
 */
public final class MemoisationExample {

    private final int[] coins;
    private final Map<String, Long> memo = new HashMap<>();

    MemoisationExample(int[] coins) {
        this.coins = coins;
    }

    /** Ways to make `amount` using coins[index..]. */
    long ways(int amount, int index) {
        if (amount == 0) {
            return 1;
        }
        if (amount < 0 || index == coins.length) {
            return 0;
        }
        String key = amount + ":" + index;
        Long cached = memo.get(key);
        if (cached != null) {
            return cached;                                   // already solved this subproblem
        }
        long result = ways(amount - coins[index], index)    // use this coin (again)
                + ways(amount, index + 1);                   // or move on to the next coin
        memo.put(key, result);
        return result;
    }

    public static void main(String[] args) {
        MemoisationExample change = new MemoisationExample(new int[] {1, 2, 5, 10, 20, 50, 100, 200});
        System.out.println(change.ways(200, 0) + " ways to make 200p");   // 73682
    }
}
