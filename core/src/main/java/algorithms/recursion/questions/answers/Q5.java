package algorithms.recursion.questions.answers;

import java.util.ArrayList;
import java.util.List;

/**
 * Q5: Backtracking: all subsets.
 *
 * At each index there are two choices: TAKE the element, or SKIP it. Recurse on the next index for
 * each choice. When you run out of elements, the current choices form one subset.
 *
 * CHOOSE, EXPLORE, UN-CHOOSE: add the element to `current`, recurse, then REMOVE it again so the list
 * is back how it was for the "skip" branch. That undo step is what makes it backtracking.
 *
 * n elements give 2^n subsets (two choices each), so the time is O(n * 2^n). 20 elements already give
 * a million subsets.
 *
 * Remember:
 * - Backtracking = a recursive search over choices, undoing each choice before trying the next.
 * - Copy `current` (new ArrayList<>(current)) when saving a result. Otherwise every saved result is the
 *   same list, which ends up empty.
 */
public final class Q5 {

    static List<List<Integer>> subsets(int[] values) {
        List<List<Integer>> results = new ArrayList<>();
        explore(values, 0, new ArrayList<>(), results);
        return results;
    }

    private static void explore(int[] values, int index, List<Integer> current, List<List<Integer>> results) {
        if (index == values.length) {
            results.add(new ArrayList<>(current));        // a copy: current keeps changing
            return;
        }
        current.add(values[index]);                       // choose: take it
        explore(values, index + 1, current, results);     // explore
        current.removeLast();                             // un-choose
        explore(values, index + 1, current, results);     // explore without it
    }

    public static void main(String[] args) {
        List<List<Integer>> all = subsets(new int[] {1, 2, 3});
        System.out.println(all.size() + " subsets: " + all);
        // 8 subsets: [[1, 2, 3], [1, 2], [1, 3], [1], [2, 3], [2], [3], []]
    }
}
