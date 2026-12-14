package algorithms.dynamicprogramming.questions.answers;

import java.util.ArrayList;
import java.util.List;

/**
 * Q6: 0/1 knapsack.
 *
 * STATE: best[i][w] = the best value using only the first i items, with capacity w.
 * RECURRENCE, for item i (weight wt, value v):
 *   skip it: best[i-1][w]
 *   take it: best[i-1][w - wt] + v   (only if wt <= w)
 *   best[i][w] = the max of the two.
 * BASE: 0 items or 0 capacity -> 0. O(n * W) time.
 * To find the chosen items, walk back: if best[i][w] != best[i-1][w], item i was taken, so subtract
 * its weight and move up a row.
 *
 * "0/1" = each item is taken once or not at all. (If items could be taken any number of times, the
 * "unbounded" version would look like coin change, Q3.)
 *
 * Remember:
 * - Knapsack pattern: for each item, the best of "skip" and "take". Resource allocation and budgeting
 *   are knapsack problems.
 * - It's O(n * W): fast when the capacity is a small integer, slow for huge capacities ("pseudo-polynomial").
 */
public final class Q6 {

    record Item(String name, int weight, int value) {
    }

    public static void main(String[] args) {
        List<Item> items = List.of(
                new Item("laptop", 3, 2000), new Item("camera", 1, 1500),
                new Item("guitar", 4, 3000), new Item("books", 2, 400));
        int capacity = 5;

        int n = items.size();
        int[][] best = new int[n + 1][capacity + 1];
        for (int i = 1; i <= n; i++) {
            Item item = items.get(i - 1);
            for (int w = 0; w <= capacity; w++) {
                best[i][w] = best[i - 1][w];                                          // skip
                if (item.weight() <= w) {
                    best[i][w] = Math.max(best[i][w], best[i - 1][w - item.weight()] + item.value()); // take
                }
            }
        }

        List<String> chosen = new ArrayList<>();
        for (int i = n, w = capacity; i > 0; i--) {
            if (best[i][w] != best[i - 1][w]) {
                chosen.add(items.get(i - 1).name());
                w -= items.get(i - 1).weight();
            }
        }
        System.out.println("best value " + best[n][capacity] + " with " + chosen.reversed()); // 4500 with [camera, guitar]
    }
}
