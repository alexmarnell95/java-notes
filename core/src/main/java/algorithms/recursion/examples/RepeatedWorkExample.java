package algorithms.recursion.examples;

/**
 * How many calls does a recursion make?
 * - Three calls each time, with little shrinking: about 1.8^n. The same small problems get solved again and
 *   again. Fix it with a loop, or by remembering answers (dynamic programming).
 * - ONE call on HALF the problem: O(log n). Save the half's result in a variable: calling twice would make it
 *   O(n) again.
 */
public final class RepeatedWorkExample {

    private static long calls;

    /** Tribonacci: each number is the sum of the three before it. 0, 0, 1, 1, 2, 4, 7, 13... */
    static long tribonacci(int n) {
        calls++;
        if (n < 3) {
            return n == 2 ? 1 : 0;
        }
        return tribonacci(n - 1) + tribonacci(n - 2) + tribonacci(n - 3);
    }

    static long tribonacciLoop(int n) {
        long a = 0;
        long b = 0;
        long c = 1;
        for (int i = 0; i < n; i++) {        // slide the three values along
            long next = a + b + c;
            a = b;
            b = c;
            c = next;
        }
        return a;
    }

    /** text repeated n times: build half, double it, and add one more if n is odd. */
    static String repeat(String text, int n) {
        calls++;
        if (n == 0) {
            return "";
        }
        String half = repeat(text, n / 2);   // one call, saved
        return n % 2 == 0 ? half + half : half + half + text;
    }

    public static void main(String[] args) {
        System.out.println(tribonacci(25) + " in " + calls + " calls");   // 755476 in 2700421 calls
        System.out.println(tribonacciLoop(25));                           // 755476: 25 steps
        calls = 0;
        System.out.println(repeat("ab", 5));                              // ababababab
        calls = 0;
        System.out.println(repeat("x", 1_000).length() + " in " + calls + " calls"); // 1000 in 11 calls
    }
}
