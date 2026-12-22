package algorithms.dynamicprogramming.examples;

import java.util.Comparator;
import java.util.LinkedList;
import java.util.List;
import java.util.stream.Stream;

/**
 * DP on two sequences: table[i][j] is the answer for the first i items of one and the first j of the other. Row 0 and column 0 mean
 * "nothing", which makes the base cases simple. O(n x m).
 *
 * LONGEST COMMON SUBSEQUENCE: in the same order, but not necessarily next to each other. (A SUBSTRING must be all together.) Used by
 * diff tools and git, and for comparing DNA.
 *   same item     1 + table[i-1][j-1]
 *   different     the better of dropping one or the other: max(table[i-1][j], table[i][j-1])
 *
 * EDIT DISTANCE: the fewest changes to turn one into the other. Used by spell checkers.
 *   same item     table[i-1][j-1]: nothing to do
 *   different     1 + the cheapest of delete [i-1][j], insert [i][j-1] and replace [i-1][j-1]
 */
public final class TwoSequencesExample {

    /** The steps two lists have in common, in order: what a diff would show as unchanged. */
    static List<String> commonSteps(List<String> a, List<String> b) {
        int[][] length = new int[a.size() + 1][b.size() + 1];
        for (int i = 1; i <= a.size(); i++) {
            for (int j = 1; j <= b.size(); j++) {
                length[i][j] = a.get(i - 1).equals(b.get(j - 1))         // item i is at index i - 1
                        ? length[i - 1][j - 1] + 1
                        : Math.max(length[i - 1][j], length[i][j - 1]);
            }
        }
        LinkedList<String> common = new LinkedList<>();
        int i = a.size();
        int j = b.size();
        while (i > 0 && j > 0) {                                         // walk back from the bottom-right corner
            if (a.get(i - 1).equals(b.get(j - 1))) {
                common.addFirst(a.get(i - 1));                           // part of the answer
                i--;
                j--;
            } else if (length[i - 1][j] >= length[i][j - 1]) {
                i--;                                                     // go towards the bigger number
            } else {
                j--;
            }
        }
        return common;
    }

    static int changesNeeded(String from, String to) {
        int[][] changes = new int[from.length() + 1][to.length() + 1];
        for (int i = 0; i <= from.length(); i++) {
            for (int j = 0; j <= to.length(); j++) {
                if (i == 0 || j == 0) {
                    changes[i][j] = i + j;                               // insert everything, or delete everything
                } else if (from.charAt(i - 1) == to.charAt(j - 1)) {
                    changes[i][j] = changes[i - 1][j - 1];
                } else {
                    changes[i][j] = 1 + Math.min(changes[i - 1][j - 1],  // replace
                            Math.min(changes[i - 1][j], changes[i][j - 1])); // delete, insert
                }
            }
        }
        return changes[from.length()][to.length()];
    }

    public static void main(String[] args) {
        System.out.println(commonSteps(List.of("chop", "fry", "stir", "serve"), List.of("wash", "chop", "boil", "stir", "serve"))); // [chop, stir, serve]
        System.out.println(changesNeeded("sunday", "saturday"));         // 3
        System.out.println(changesNeeded("", "abc"));                    // 3

        String typed = "bannana";                                        // the closest match has the fewest changes
        String best = Stream.of("cabana", "banana", "bandana")
                .min(Comparator.comparingInt(word -> changesNeeded(typed, word)))
                .orElseThrow();
        System.out.println(best);                                        // banana
    }
}
