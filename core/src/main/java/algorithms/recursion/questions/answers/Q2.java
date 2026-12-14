package algorithms.recursion.questions.answers;

/**
 * Q2: Recursion on arrays and strings.
 *
 * Pattern: handle ONE element (the first, or the two ends), and recurse on the rest.
 * For arrays, pass an INDEX to a helper rather than copying the array each time, which would make
 * sum O(n^2).
 *
 *   sum          time O(n), stack O(n)
 *   reverse      time O(n^2) here, because each substring and + copies the string, stack O(n).
 *                Fine to learn from, but use StringBuilder.reverse() in real code.
 *   isPalindrome time O(n) with indexes, stack O(n/2)
 *
 * Remember:
 * - A "helper with extra parameters" (index, low/high) is the standard way to recurse over part of an
 *   array without copying.
 * - Recursive != efficient. Watch out for hidden copying (substring, Arrays.copyOf) in each call.
 */
public final class Q2 {

    static int sum(int[] values) {
        return sum(values, 0);
    }

    private static int sum(int[] values, int index) {
        if (index == values.length) {
            return 0;                                   // base case: nothing left
        }
        return values[index] + sum(values, index + 1);
    }

    static String reverse(String s) {
        if (s.length() <= 1) {
            return s;
        }
        return reverse(s.substring(1)) + s.charAt(0);  // reverse the rest, then put the first char last
    }

    static boolean isPalindrome(String s) {
        return isPalindrome(s, 0, s.length() - 1);
    }

    private static boolean isPalindrome(String s, int left, int right) {
        if (left >= right) {
            return true;                                // 0 or 1 characters left
        }
        return s.charAt(left) == s.charAt(right) && isPalindrome(s, left + 1, right - 1);
    }

    public static void main(String[] args) {
        System.out.println(sum(new int[] {1, 2, 3, 4}));    // 10
        System.out.println(reverse("recursion"));            // noisrucer
        System.out.println(isPalindrome("racecar"));         // true
        System.out.println(isPalindrome("java"));            // false
    }
}
