package algorithms.twopointers.questions.answers;

import java.util.HashMap;
import java.util.Map;

/**
 * Q7: Variable-size sliding window: longest substring without repeats.
 *
 * The window is s[left..right]. Move `right` forward one character at a time. If that character is
 * already inside the window, move `left` to just past its previous position, so the window has no
 * repeats again. Track the biggest window seen. Each pointer only moves forward, so it's O(n).
 *
 * A Map of "character -> last index seen" lets `left` JUMP straight past the repeat, instead of
 * shrinking one step at a time.
 *
 * Remember:
 * - Variable window: EXPAND right every step, SHRINK left while the window breaks the rule.
 * - Both pointers only move forward, so the total work is O(n), even with the inner shrinking.
 * - Check that the previous index is still INSIDE the window (>= left) before jumping, or left could
 *   move backwards.
 */
public final class Q7 {

    static String longestWithoutRepeats(String s) {
        Map<Character, Integer> lastSeen = new HashMap<>();
        int left = 0;
        int bestStart = 0;
        int bestLength = 0;
        for (int right = 0; right < s.length(); right++) {
            char c = s.charAt(right);
            Integer previous = lastSeen.get(c);
            if (previous != null && previous >= left) {
                left = previous + 1;                  // shrink: jump past the repeat
            }
            lastSeen.put(c, right);
            if (right - left + 1 > bestLength) {
                bestLength = right - left + 1;
                bestStart = left;
            }
        }
        return s.substring(bestStart, bestStart + bestLength);
    }

    public static void main(String[] args) {
        for (String s : new String[] {"abcabcbb", "bbbbb", "pwwkew", "abba", ""}) {
            String best = longestWithoutRepeats(s);
            System.out.println("\"" + s + "\" -> \"" + best + "\" (" + best.length() + ")");
        }
        // abc (3), b (1), wke (3), ab (2), "" (0)
    }
}
