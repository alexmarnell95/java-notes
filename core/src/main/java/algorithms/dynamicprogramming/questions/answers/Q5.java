package algorithms.dynamicprogramming.questions.answers;

/**
 * Q5: Longest common subsequence.
 *
 * SUBSEQUENCE: characters in the same order, but NOT necessarily next to each other ("ACE" is a
 * subsequence of "ABCDE"). A SUBSTRING must be contiguous.
 *
 * STATE: lcs[i][j] = the LCS length of the first i characters of a and the first j characters of b.
 * RECURRENCE:
 *   a[i-1] == b[j-1] -> lcs[i][j] = lcs[i-1][j-1] + 1      (use the matching character)
 *   otherwise        -> lcs[i][j] = max(lcs[i-1][j], lcs[i][j-1])   (drop a character from one of them)
 * BASE: row 0 and column 0 are 0 (an empty string has nothing in common). O(n * m).
 * Rebuilding the subsequence: walk back from the bottom-right corner, following the choices.
 *
 * Uses: diff tools (git diff shows the lines NOT in the LCS of the two files), DNA comparison, and
 * plagiarism checks.
 *
 * Remember:
 * - Two-sequence DP: a table indexed by prefix lengths, with an extra row and column for "empty".
 * - Matching characters move diagonally. Otherwise take the better of up and left.
 */
public final class Q5 {

    static String lcs(String a, String b) {
        int[][] table = new int[a.length() + 1][b.length() + 1];
        for (int i = 1; i <= a.length(); i++) {
            for (int j = 1; j <= b.length(); j++) {
                table[i][j] = a.charAt(i - 1) == b.charAt(j - 1)
                        ? table[i - 1][j - 1] + 1
                        : Math.max(table[i - 1][j], table[i][j - 1]);
            }
        }
        StringBuilder sb = new StringBuilder();
        int i = a.length();
        int j = b.length();
        while (i > 0 && j > 0) {
            if (a.charAt(i - 1) == b.charAt(j - 1)) {
                sb.append(a.charAt(i - 1));            // part of the LCS: go diagonally
                i--;
                j--;
            } else if (table[i - 1][j] >= table[i][j - 1]) {
                i--;
            } else {
                j--;
            }
        }
        return sb.reverse().toString();
    }

    public static void main(String[] args) {
        String result = lcs("ABCBDAB", "BDCABA");
        System.out.println(result + " (length " + result.length() + ")");     // BCBA (length 4)
        System.out.println(lcs("the cat sat", "the hat sat on"));             // "the at sat"
    }
}
