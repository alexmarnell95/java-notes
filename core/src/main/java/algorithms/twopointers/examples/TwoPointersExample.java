package algorithms.twopointers.examples;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

/**
 * Two pointers from both ends, moving towards each other. O(n) time and O(1) space, where checking every pair would
 * be O(n^2).
 *
 * For a sum in a SORTED array: if the sum is too small, move left up. That's safe because left's value is already
 * paired with the biggest one available, so no other partner could work either. The same goes for right when it's
 * too big. On unsorted data, use a HashMap of the values seen so far instead.
 */
public final class TwoPointersExample {

    /** The pair whose sum is closest to the target. */
    static int[] closestPair(int[] sorted, int target) {
        int left = 0;
        int right = sorted.length - 1;
        int[] best = {};
        int bestGap = Integer.MAX_VALUE;
        while (left < right) {                          // not <= : that would pair a value with itself
            int sum = sorted[left] + sorted[right];
            if (Math.abs(target - sum) < bestGap) {
                bestGap = Math.abs(target - sum);
                best = new int[] {sorted[left], sorted[right]};
            }
            if (sum == target) {
                break;
            } else if (sum < target) {
                left++;                                 // need a bigger sum
            } else {
                right--;                                // need a smaller sum
            }
        }
        return best;
    }

    /** Unsorted: have we already seen the value that would complete the pair? O(n) time, O(n) space. */
    static String pairWithDifference(int[] values, int difference) {
        Map<Integer, Integer> indexOf = new HashMap<>();
        for (int i = 0; i < values.length; i++) {
            Integer earlier = indexOf.get(values[i] - difference);
            if (earlier != null) {
                return "indexes " + earlier + " and " + i;
            }
            indexOf.put(values[i], i);                  // added AFTER checking, so it can't match itself
        }
        return "none";
    }

    static void reverseWords(String[] words) {
        for (int left = 0, right = words.length - 1; left < right; left++, right--) { // the middle one can stay
            String saved = words[left];
            words[left] = words[right];
            words[right] = saved;
        }
    }

    /** Skip what you don't want with an inner loop, instead of making a cleaned copy. */
    static boolean sameDigitsBothWays(String s) {
        int left = 0;
        int right = s.length() - 1;
        while (left < right) {
            if (!Character.isDigit(s.charAt(left))) {
                left++;
            } else if (!Character.isDigit(s.charAt(right))) {
                right--;
            } else if (s.charAt(left++) != s.charAt(right--)) { // compare, then move both
                return false;
            }
        }
        return true;
    }

    public static void main(String[] args) {
        System.out.println(Arrays.toString(closestPair(new int[] {1, 3, 8, 12}, 10))); // [1, 8]
        System.out.println(pairWithDifference(new int[] {9, 2, 7, 5}, 3));    // indexes 1 and 3: 5 - 2
        String[] words = {"one", "two", "three"};
        reverseWords(words);
        System.out.println(Arrays.toString(words));                          // [three, two, one]
        System.out.println(sameDigitsBothWays("12-3 (21)") + " " + sameDigitsBothWays("12-34")); // true false
    }
}
