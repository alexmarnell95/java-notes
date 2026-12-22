package algorithms.recursion.examples;

/**
 * Recursion: a method that calls itself on a smaller problem.
 *   BASE CASE       small enough to answer directly: stops the recursion
 *   RECURSIVE CASE  make the problem smaller, call yourself, and use the result
 *
 * Each call waits on the call stack until the one it made returns, so depth costs memory: n calls deep is O(n)
 * space. With no base case (or one that's never reached) you get a StackOverflowError.
 *
 * When a method needs extra parameters, such as an index, give callers a simple version that calls a private
 * helper. An index is also better than substring or copyOfRange, which copy: that turns O(n) into O(n^2).
 */
public final class RecursionExample {

    static int countDigits(long n) {
        if (n < 10) {
            return 1;                        // base case
        }
        return 1 + countDigits(n / 10);      // recursive case: one fewer digit
    }

    /** Prints each call and return, indented by depth, to show the call stack growing and shrinking. */
    static int sumDigits(int n, String indent) {
        System.out.println(indent + "sumDigits(" + n + ")");
        int result = n < 10 ? n : n % 10 + sumDigits(n / 10, indent + "  ");
        System.out.println(indent + "= " + result);
        return result;
    }

    static int max(int[] values) {
        return max(values, 0);               // callers don't need to know about the index
    }

    private static int max(int[] values, int index) {
        if (index == values.length - 1) {
            return values[index];            // only one left
        }
        return Math.max(values[index], max(values, index + 1));  // this one, or the best of the rest
    }

    static int count(String s, char c) {     // the first character, plus the answer for the rest
        if (s.isEmpty()) {
            return 0;
        }
        return (s.charAt(0) == c ? 1 : 0) + count(s.substring(1), c);
    }

    /** Two indexes moving towards each other. */
    static boolean sameBothWays(int[] a, int left, int right) {
        if (left >= right) {
            return true;                     // met in the middle, with no differences
        }
        return a[left] == a[right] && sameBothWays(a, left + 1, right - 1);
    }

    public static void main(String[] args) {
        System.out.println(countDigits(12345));                         // 5
        sumDigits(472, "");
        // sumDigits(472)
        //   sumDigits(47)
        //     sumDigits(4)
        //     = 4
        //   = 11
        // = 13
        System.out.println(max(new int[] {3, 9, 4}));                   // 9
        System.out.println(count("banana", 'a'));                       // 3
        System.out.println(sameBothWays(new int[] {1, 2, 1}, 0, 2));    // true
    }
}
