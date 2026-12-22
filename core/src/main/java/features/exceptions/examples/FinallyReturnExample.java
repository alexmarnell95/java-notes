package features.exceptions.examples;

/**
 * Never return or throw from a finally block: it silently replaces whatever the try block was doing, so a
 * real exception disappears. (javac -Xlint warns: "finally clause cannot complete normally".)
 */
public final class FinallyReturnExample {

    @SuppressWarnings("finally")
    static String losesTheException() {
        try {
            throw new IllegalStateException("disk is full");
        } finally {
            return "all fine";                          // the exception is thrown away
        }
    }

    static String keepsTheException() {
        try {
            throw new IllegalStateException("disk is full");
        } finally {
            System.out.println("cleaning up");          // clean up only: no return, no throw
        }
    }

    public static void main(String[] args) {
        System.out.println(losesTheException());        // all fine: the caller never finds out
        try {
            keepsTheException();
        } catch (IllegalStateException e) {
            System.out.println(e.getMessage());         // disk is full
        }
    }
}
