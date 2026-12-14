package algorithms.dynamicprogramming.questions.answers;

import java.util.Comparator;
import java.util.List;

/**
 * Q7: Edit distance.
 *
 * STATE: d[i][j] = the edits to turn the first i characters of a into the first j characters of b.
 * RECURRENCE:
 *   same character -> d[i-1][j-1]                       (free, like LCS's diagonal)
 *   otherwise      -> 1 + min( d[i-1][j]     delete a's character,
 *                              d[i][j-1]     insert b's character,
 *                              d[i-1][j-1]   replace one with the other )
 * BASE: d[i][0] = i (delete everything), d[0][j] = j (insert everything). O(n * m).
 *
 *   kitten -> sitten (replace k with s) -> sittin (replace e with i) -> sitting (insert g) = 3
 *
 * Remember:
 * - Edit distance (Levenshtein) = LCS-style table + three choices. Used for spell checkers, fuzzy
 *   search, "did you mean...?", and DNA alignment.
 * - The first row and column are the "turn into or from an empty string" base cases.
 */
public final class Q7 {

    static int editDistance(String a, String b) {
        int[][] d = new int[a.length() + 1][b.length() + 1];
        for (int i = 0; i <= a.length(); i++) {
            d[i][0] = i;
        }
        for (int j = 0; j <= b.length(); j++) {
            d[0][j] = j;
        }
        for (int i = 1; i <= a.length(); i++) {
            for (int j = 1; j <= b.length(); j++) {
                if (a.charAt(i - 1) == b.charAt(j - 1)) {
                    d[i][j] = d[i - 1][j - 1];
                } else {
                    d[i][j] = 1 + Math.min(d[i - 1][j - 1], Math.min(d[i - 1][j], d[i][j - 1]));
                }
            }
        }
        return d[a.length()][b.length()];
    }

    public static void main(String[] args) {
        System.out.println("kitten -> sitting: " + editDistance("kitten", "sitting"));  // 3
        System.out.println("flaw -> lawn: " + editDistance("flaw", "lawn"));            // 2

        List<String> dictionary = List.of("synchronized", "volatile", "transient", "interface", "instanceof");
        for (String typo : new String[] {"volitile", "synchronised", "instanseof"}) {
            String best = dictionary.stream().min(Comparator.comparingInt(w -> editDistance(typo, w))).orElseThrow();
            System.out.println("did you mean '" + best + "' for '" + typo + "'?");
        }
    }
}
