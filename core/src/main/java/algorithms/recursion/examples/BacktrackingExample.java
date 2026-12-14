package algorithms.recursion.examples;

import java.util.ArrayList;
import java.util.List;

/**
 * Backtracking: choose, explore, un-choose. Here: all combinations of k numbers from 1..n.
 */
public final class BacktrackingExample {

    static void combinations(int start, int n, int k, List<Integer> current, List<List<Integer>> results) {
        if (current.size() == k) {
            results.add(new ArrayList<>(current));     // save a copy
            return;
        }
        for (int i = start; i <= n; i++) {
            current.add(i);                            // choose
            combinations(i + 1, n, k, current, results); // explore
            current.removeLast();                      // un-choose
        }
    }

    public static void main(String[] args) {
        List<List<Integer>> results = new ArrayList<>();
        combinations(1, 4, 2, new ArrayList<>(), results);
        System.out.println(results);   // [[1, 2], [1, 3], [1, 4], [2, 3], [2, 4], [3, 4]]
    }
}
