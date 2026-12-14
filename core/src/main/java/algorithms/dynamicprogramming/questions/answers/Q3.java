package algorithms.dynamicprogramming.questions.answers;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Q3: Coin change, and why greedy fails.
 *
 * GREEDY (biggest coin first) for 6 with {1, 3, 4}: 4 + 1 + 1 = 3 coins. The best is 3 + 3 = 2 coins.
 * Greedy happens to work for real currencies (designed "canonical" coin systems), but not in general.
 *
 * DP: STATE minCoins[a] = the fewest coins that make amount a.
 * RECURRENCE: try every coin c as the LAST coin: minCoins[a] = 1 + min(minCoins[a - c]).
 * BASE: minCoins[0] = 0. Unreachable amounts stay "infinity".
 * O(amount * coins) time. Remembering WHICH coin gave each best value lets you rebuild the answer by
 * walking back from the target.
 *
 * Remember:
 * - Greedy is fast but only correct for some problems. DP tries every choice for the last step.
 * - To return the actual solution (not just its size), store the choice made at each state and walk back.
 * - Use amount + 1 (or Integer.MAX_VALUE with care) as "infinity", to avoid overflow when adding 1.
 */
public final class Q3 {

    static List<Integer> greedy(int[] coinsDescending, int amount) {
        List<Integer> used = new ArrayList<>();
        for (int c : coinsDescending) {
            while (amount >= c) {
                used.add(c);
                amount -= c;
            }
        }
        return used;
    }

    static List<Integer> fewestCoins(int[] coins, int amount) {
        int infinity = amount + 1;
        int[] minCoins = new int[amount + 1];
        int[] lastCoin = new int[amount + 1];
        Arrays.fill(minCoins, infinity);
        minCoins[0] = 0;
        for (int a = 1; a <= amount; a++) {
            for (int c : coins) {
                if (c <= a && minCoins[a - c] + 1 < minCoins[a]) {
                    minCoins[a] = minCoins[a - c] + 1;
                    lastCoin[a] = c;
                }
            }
        }
        if (minCoins[amount] == infinity) {
            return null;                                   // impossible
        }
        List<Integer> used = new ArrayList<>();
        for (int a = amount; a > 0; a -= lastCoin[a]) {
            used.add(lastCoin[a]);                         // walk back through the choices
        }
        return used;
    }

    public static void main(String[] args) {
        System.out.println("greedy: " + greedy(new int[] {4, 3, 1}, 6));        // [4, 1, 1]
        System.out.println("DP:     " + fewestCoins(new int[] {1, 3, 4}, 6));   // [3, 3]
        System.out.println("UK coins for 289p: " + fewestCoins(new int[] {1, 2, 5, 10, 20, 50, 100, 200}, 289));
        System.out.println("{5, 10} for 3: " + fewestCoins(new int[] {5, 10}, 3)); // null
    }
}
