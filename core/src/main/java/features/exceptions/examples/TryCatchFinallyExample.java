package features.exceptions.examples;

/**
 * try / catch / finally: handle an exception, and run clean-up code whatever happens. finally runs after
 * success, after a caught exception, after an uncaught one, and even after a return.
 */
public final class TryCatchFinallyExample {

    static double divideOr(int a, int b, double fallback) {
        try {
            return a / b;                               // throws ArithmeticException if b is 0
        } catch (ArithmeticException e) {
            System.out.println("caught: " + e.getMessage());
            return fallback;
        } finally {
            System.out.println("finally always runs");  // before the method actually returns
        }
    }

    public static void main(String[] args) {
        System.out.println(divideOr(10, 2, -1));        // "finally always runs", then 5.0
        System.out.println(divideOr(10, 0, -1));        // "caught: / by zero", "finally always runs", then -1.0
    }
}
