package algorithms.recursion.questions.answers;

/**
 * Q1: Base case and recursive case: factorial.
 *
 * BASE CASE: a case small enough to answer directly (n <= 1 -> 1). It stops the recursion.
 * RECURSIVE CASE: solve a SMALLER version of the same problem, and build on it (n * factorial(n - 1)).
 *
 * factorial(4): each call waits on the stack for the one it made.
 *   factorial(4) -> 4 * factorial(3)
 *                       -> 3 * factorial(2)
 *                              -> 2 * factorial(1) -> 1    (base case: start unwinding)
 *                              <- 2
 *                       <- 6
 *                <- 24
 *
 * No base case: the calls never stop, each one adds a stack frame, and you get a StackOverflowError
 * after some thousands of calls (jvm Q4).
 *
 * Remember:
 * - Every recursive function needs a base case, and every recursive call must move TOWARDS it.
 * - Each call uses a stack frame. Recursion depth = stack space used. Java doesn't optimise tail calls,
 *   so very deep recursion (e.g. 100,000 levels) needs a loop instead.
 */
public final class Q1 {

    static long factorial(int n) {
        if (n <= 1) {                     // base case
            return 1;
        }
        return n * factorial(n - 1);      // recursive case: a smaller problem
    }

    static long factorialTraced(int n, String indent) {
        System.out.println(indent + "factorial(" + n + ")");
        long result = n <= 1 ? 1 : n * factorialTraced(n - 1, indent + "  ");
        System.out.println(indent + "returns " + result);
        return result;
    }

    public static void main(String[] args) {
        System.out.println(factorial(5));     // 120
        System.out.println(factorial(20));    // 2432902008176640000 (21! overflows a long)
        factorialTraced(4, "");
    }
}
