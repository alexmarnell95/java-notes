package algorithms.dynamicprogramming.examples;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Bottom-up DP. The steps are always the same:
 *   1. Say in words what table[i] means.
 *   2. Write the RECURRENCE: table[i] from smaller entries.
 *   3. Fill in the base cases, then work upwards.
 *   4. If only the last few entries are used, keep those instead of the whole table.
 *   5. To know HOW the best answer was made, record the choice made at each entry, then walk back.
 */
public final class TabulationExample {

    /** cheapest[i] = the least it costs to reach step i, climbing 1 or 2 at a time and paying for each step you land on. */
    static int cheapestClimb(int[] cost) {
        int[] cheapest = new int[cost.length + 1];               // the last entry is the top, just past the end
        for (int i = 2; i <= cost.length; i++) {                 // entries 0 and 1 are free starting places
            cheapest[i] = Math.min(cheapest[i - 1] + cost[i - 1], cheapest[i - 2] + cost[i - 2]);
        }
        return cheapest[cost.length];
    }

    static int cheapestClimbTwoValues(int[] cost) {
        int twoBack = 0;
        int oneBack = 0;
        for (int i = 2; i <= cost.length; i++) {
            int here = Math.min(oneBack + cost[i - 1], twoBack + cost[i - 2]);
            twoBack = oneBack;
            oneBack = here;
        }
        return oneBack;
    }

    /**
     * fewest[n] = the fewest stamps that add up to n: 1 + the best of fewest[n - stamp], over every stamp.
     * GREEDY (always take the biggest) can fail: for 8 with stamps of 1, 4 and 5 it takes 5, 1, 1, 1 instead of 4, 4. DP tries them all.
     */
    static List<Integer> fewestStamps(int[] stamps, int postage) {
        int[] fewest = new int[postage + 1];
        int[] lastStamp = new int[postage + 1];                  // the choice made at each amount
        Arrays.fill(fewest, 1, postage + 1, Integer.MAX_VALUE);  // MAX_VALUE = impossible. fewest[0] stays 0
        for (int n = 1; n <= postage; n++) {
            for (int stamp : stamps) {
                if (stamp <= n && fewest[n - stamp] != Integer.MAX_VALUE && fewest[n - stamp] + 1 < fewest[n]) {
                    fewest[n] = fewest[n - stamp] + 1;           // (MAX_VALUE + 1 would overflow, so check first)
                    lastStamp[n] = stamp;
                }
            }
        }
        if (fewest[postage] == Integer.MAX_VALUE) {
            return List.of();
        }
        List<Integer> used = new ArrayList<>();
        for (int left = postage; left > 0; left -= lastStamp[left]) {
            used.add(lastStamp[left]);                           // walk back through the choices
        }
        return used;
    }

    /** best[i] = the length of the longest increasing subsequence that ENDS at i. O(n^2). */
    static int longestIncreasing(int[] values) {
        int[] best = new int[values.length];
        int overall = 0;
        for (int i = 0; i < values.length; i++) {
            best[i] = 1;                                         // base: the element on its own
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
        int[] cost = {10, 15, 20};
        System.out.println(cheapestClimb(cost) + " " + cheapestClimbTwoValues(cost)); // 15 15: start on the 15
        System.out.println(fewestStamps(new int[] {1, 4, 5}, 8));                    // [4, 4]
        System.out.println(fewestStamps(new int[] {4, 6}, 7));                       // []: impossible
        System.out.println(longestIncreasing(new int[] {10, 9, 2, 5, 3, 7, 101, 18})); // 4: 2, 3, 7, 18
    }
}
