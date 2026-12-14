package features.exceptions.examples;

/**
 * try / catch / finally: handle an exception, and run clean-up code whatever happens.
 */
public final class TryCatchFinallyExample {

    public static void main(String[] args) {
        try {
            int divisor = 0;
            int result = 10 / divisor;                  // throws ArithmeticException
            System.out.println(result);                 // never reached
        } catch (ArithmeticException e) {
            System.out.println("Caught: " + e.getMessage());
        } finally {
            System.out.println("finally always runs");
        }
    }
}
