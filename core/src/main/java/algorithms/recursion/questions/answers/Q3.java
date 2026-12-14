package algorithms.recursion.questions.answers;

/**
 * Q3: Fibonacci and repeated work.
 *
 * fib(n) = fib(n-1) + fib(n-2) calls itself TWICE, and the two calls repeat each other's work:
 * fib(5) computes fib(3) twice, fib(2) three times... The number of calls grows like 1.6^n, so it's
 * exponential. fib(30) makes over 2.6 million calls, and fib(50) would take minutes.
 *
 * Fix: notice that each value only needs the previous two. Build up from the bottom in a loop:
 * O(n) time, O(1) space. (Caching each result instead is "memoisation": see dynamicprogramming.)
 *
 * Remember:
 * - Two (or more) recursive calls on overlapping subproblems = exponential time. A warning sign for
 *   dynamic programming.
 * - Draw the call tree. Repeated nodes mean repeated work.
 */
public final class Q3 {

    private static long calls;

    static long fibNaive(int n) {
        calls++;
        if (n < 2) {
            return n;
        }
        return fibNaive(n - 1) + fibNaive(n - 2);
    }

    static long fibIterative(int n) {
        long previous = 0;
        long current = 1;
        if (n == 0) {
            return 0;
        }
        for (int i = 2; i <= n; i++) {
            long next = previous + current;
            previous = current;
            current = next;
        }
        return current;
    }

    public static void main(String[] args) {
        long start = System.nanoTime();
        long result = fibNaive(30);
        System.out.println("naive fib(30) = " + result + " using " + calls + " calls in "
                + (System.nanoTime() - start) / 1_000_000 + " ms");   // 832040 using 2692537 calls
        System.out.println("iterative fib(30) = " + fibIterative(30) + ", fib(90) = " + fibIterative(90));
    }
}
