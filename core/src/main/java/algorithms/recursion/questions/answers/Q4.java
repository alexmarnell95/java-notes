package algorithms.recursion.questions.answers;

/**
 * Q4: Fast power: halving the problem.
 *
 * x^n = (x^(n/2))^2 when n is even, and x * (x^(n/2))^2 when n is odd. Compute x^(n/2) ONCE and square
 * it, and the problem halves with each call: O(log n) multiplications. x^1,000,000 takes about 30,
 * instead of a million.
 *
 * Remember:
 * - Halving the problem each step gives O(log n), just like binary search.
 * - Compute the half ONCE and store it in a variable. Writing power(x, n/2) * power(x, n/2) recomputes
 *   it, and you're back to O(n).
 * - The same trick is used for modular exponentiation in cryptography (BigInteger.modPow).
 */
public final class Q4 {

    private static int multiplications;

    static long power(long base, int exponent) {
        if (exponent == 0) {
            return 1;
        }
        long half = power(base, exponent / 2);
        multiplications++;
        long result = half * half;
        if (exponent % 2 == 1) {
            multiplications++;
            result *= base;
        }
        return result;
    }

    static long powerLoop(long base, int exponent) {
        long result = 1;
        for (int i = 0; i < exponent; i++) {
            multiplications++;
            result *= base;
        }
        return result;
    }

    public static void main(String[] args) {
        multiplications = 0;
        System.out.println("fast: 3^39 = " + power(3, 39) + " in " + multiplications + " multiplications");
        multiplications = 0;
        System.out.println("loop: 3^39 = " + powerLoop(3, 39) + " in " + multiplications + " multiplications");
    }
}
