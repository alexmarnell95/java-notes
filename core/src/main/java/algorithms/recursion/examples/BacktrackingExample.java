package algorithms.recursion.examples;

import java.util.ArrayList;
import java.util.List;

/**
 * Backtracking: try every possibility by building an answer one step at a time.
 *   CHOOSE     add something to the current answer
 *   EXPLORE    recurse
 *   UN-CHOOSE  take it back off, ready for the next option
 *
 * There's one `current` list, shared by every call, so save a COPY of it. Otherwise all the results are the same
 * list, which is empty by the end.
 *
 * How many results? Take-or-skip for n items: 2^n. All orderings of n items: n!.
 */
public final class BacktrackingExample {

    /** A loop of options: all combinations of k numbers from 1..n. */
    static void combinations(int start, int n, int k, List<Integer> current, List<List<Integer>> results) {
        if (current.size() == k) {
            results.add(new ArrayList<>(current));       // save a copy
            return;
        }
        for (int i = start; i <= n; i++) {
            current.add(i);                              // choose
            combinations(i + 1, n, k, current, results); // explore
            current.removeLast();                        // un-choose
        }
    }

    /** Take it or skip it: every group of coins with exactly this total. */
    static void groupsWithTotal(int[] coins, int index, int left, List<Integer> current, List<List<Integer>> results) {
        if (index == coins.length) {                     // a decision has been made about every coin
            if (left == 0) {
                results.add(new ArrayList<>(current));
            }
            return;
        }
        current.add(coins[index]);                       // take it...
        groupsWithTotal(coins, index + 1, left - coins[index], current, results);
        current.removeLast();                            // ...undo...
        groupsWithTotal(coins, index + 1, left, current, results); // ...and skip it
    }

    /**
     * Every ORDER: used[] marks what's already in the current answer. To avoid repeats when values are equal, sort
     * them, and only use the second of two equal values if the first is in use. So equal ones go in one order only.
     */
    static void orders(int[] sorted, boolean[] used, List<Integer> current, List<List<Integer>> results) {
        if (current.size() == sorted.length) {
            results.add(new ArrayList<>(current));
            return;
        }
        for (int i = 0; i < sorted.length; i++) {
            boolean repeat = i > 0 && sorted[i] == sorted[i - 1] && !used[i - 1];
            if (used[i] || repeat) {
                continue;
            }
            used[i] = true;                              // choose (two things to change...)
            current.add(sorted[i]);
            orders(sorted, used, current, results);
            current.removeLast();                        // un-choose (...so two to undo)
            used[i] = false;
        }
    }

    public static void main(String[] args) {
        List<List<Integer>> results = new ArrayList<>();
        combinations(1, 4, 2, new ArrayList<>(), results);
        System.out.println(results);   // [[1, 2], [1, 3], [1, 4], [2, 3], [2, 4], [3, 4]]

        results.clear();
        groupsWithTotal(new int[] {5, 2, 3, 1}, 0, 6, new ArrayList<>(), results);
        System.out.println(results);   // [[5, 1], [2, 3, 1]]

        results.clear();
        orders(new int[] {4, 7, 7}, new boolean[3], new ArrayList<>(), results);
        System.out.println(results);   // [[4, 7, 7], [7, 4, 7], [7, 7, 4]]: 3, not 3! = 6
    }
}
