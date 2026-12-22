package algorithms.twopointers.examples;

import java.util.HashMap;
import java.util.Map;

/**
 * Sliding window: keep a running total for a stretch of neighbours, and update it as the window moves, instead of adding
 * everything up again. O(n), because each element enters once and leaves once.
 *
 *   FIXED size      add the one coming in, take off the one going out
 *   VARIABLE size   grow on the right, then shrink from the left while a rule is broken (or while it's still met,
 *                   if you want the shortest)
 */
public final class SlidingWindowExample {

    /** Fixed: the lowest average of any k days in a row. */
    static double lowestAverage(int[] temperatures, int k) {
        int sum = 0;
        for (int i = 0; i < k; i++) {
            sum += temperatures[i];                  // the first window
        }
        int lowest = sum;
        for (int i = k; i < temperatures.length; i++) {
            sum += temperatures[i] - temperatures[i - k]; // slide: one in, one out
            lowest = Math.min(lowest, sum);
        }
        return (double) lowest / k;
    }

    /** Variable: the shortest window whose sum is at least a target. 0 if there isn't one. */
    static int shortestWindowWithSum(int[] values, int target) {
        int left = 0;
        int sum = 0;
        int best = Integer.MAX_VALUE;
        for (int right = 0; right < values.length; right++) {
            sum += values[right];                    // expand
            while (sum >= target) {                  // shrink while still valid
                best = Math.min(best, right - left + 1);
                sum -= values[left++];
            }
        }
        return best == Integer.MAX_VALUE ? 0 : best;
    }

    /** Variable, with a Map of what's in the window: the longest stretch with at most k different letters. */
    static String longestWithKLetters(String s, int k) {
        Map<Character, Integer> inWindow = new HashMap<>();
        int left = 0;
        int bestStart = 0;
        int bestLength = 0;
        for (int right = 0; right < s.length(); right++) {
            inWindow.merge(s.charAt(right), 1, Integer::sum);
            while (inWindow.size() > k) {            // too many: drop letters from the left until it's allowed
                char leaving = s.charAt(left++);
                inWindow.computeIfPresent(leaving, (_, n) -> n == 1 ? null : n - 1); // null removes the entry
            }
            if (right - left + 1 > bestLength) {     // remember where the best one was, not just how long
                bestLength = right - left + 1;
                bestStart = left;
            }
        }
        return s.substring(bestStart, bestStart + bestLength);
    }

    public static void main(String[] args) {
        System.out.println(lowestAverage(new int[] {9, 4, 2, 6, 7}, 3));            // 4.0: (4 + 2 + 6) / 3
        System.out.println(shortestWindowWithSum(new int[] {2, 3, 1, 2, 4, 3}, 7)); // 2: [4, 3]
        System.out.println(longestWithKLetters("aabacbebebe", 2));                  // bebebe
    }
}
