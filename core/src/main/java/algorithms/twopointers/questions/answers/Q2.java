package algorithms.twopointers.questions.answers;

/**
 * Q2: Palindrome check.
 *
 * Same shape as Q1: compare the two ends and move inwards. Each pointer skips over characters that
 * don't count, so no cleaned-up copy is needed. O(n) time, O(1) space.
 *
 * Remember:
 * - Character.isLetterOrDigit and Character.toLowerCase avoid building new strings.
 * - Skipping loops need their own `left < right` check, or a string of only punctuation runs off the end.
 */
public final class Q2 {

    static boolean isPalindrome(String s) {
        int left = 0;
        int right = s.length() - 1;
        while (left < right) {
            while (left < right && !Character.isLetterOrDigit(s.charAt(left))) {
                left++;
            }
            while (left < right && !Character.isLetterOrDigit(s.charAt(right))) {
                right--;
            }
            if (Character.toLowerCase(s.charAt(left)) != Character.toLowerCase(s.charAt(right))) {
                return false;
            }
            left++;
            right--;
        }
        return true;
    }

    public static void main(String[] args) {
        System.out.println(isPalindrome("A man, a plan, a canal: Panama"));  // true
        System.out.println(isPalindrome("race a car"));                      // false
        System.out.println(isPalindrome(".,!"));                             // true
    }
}
