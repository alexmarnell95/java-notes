package algorithms.recursion.questions.answers;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Q6: Backtracking: all permutations.
 *
 * Fill the result one position at a time. For each position, try every character that hasn't been
 * USED yet: mark it used, recurse, then unmark it (choose, explore, un-choose, as in Q5).
 * n distinct characters give n! permutations (n choices, then n - 1, ...). 10 characters: 3,628,800.
 *
 * Skipping duplicates: SORT the characters first, so equal ones are next to each other. Then skip a
 * character if it equals the previous one AND the previous one isn't currently used. That way, equal
 * characters are always used in the same order, and each distinct permutation is produced once.
 *
 * Remember:
 * - Subsets: 2^n (take or skip). Permutations: n! (which one goes next). Both explode quickly.
 * - "Sort, then skip equal neighbours" is the standard way to avoid duplicate results in backtracking.
 */
public final class Q6 {

    static List<String> permutations(String s) {
        char[] chars = s.toCharArray();
        Arrays.sort(chars);
        List<String> results = new ArrayList<>();
        build(chars, new boolean[chars.length], new StringBuilder(), results);
        return results;
    }

    private static void build(char[] chars, boolean[] used, StringBuilder current, List<String> results) {
        if (current.length() == chars.length) {
            results.add(current.toString());
            return;
        }
        for (int i = 0; i < chars.length; i++) {
            if (used[i]) {
                continue;
            }
            if (i > 0 && chars[i] == chars[i - 1] && !used[i - 1]) {
                continue;                                  // skip duplicates
            }
            used[i] = true;                                // choose
            current.append(chars[i]);
            build(chars, used, current, results);          // explore
            current.deleteCharAt(current.length() - 1);    // un-choose
            used[i] = false;
        }
    }

    public static void main(String[] args) {
        System.out.println(permutations("abc"));   // [abc, acb, bac, bca, cab, cba]
        System.out.println(permutations("aab"));   // [aab, aba, baa] - not 6
    }
}
