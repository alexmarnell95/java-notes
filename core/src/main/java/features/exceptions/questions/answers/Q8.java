package features.exceptions.questions.answers;

/**
 * Q8: return inside finally.
 *
 * The caller gets 42, and the exception disappears completely. The finally block's return replaces
 * whatever the try block was doing, including throwing an exception.
 *
 * Remember:
 * - Never return, throw, break or continue from a finally block. It silently throws away the
 *   exception (or return value) from try/catch, and bugs become invisible.
 * - finally is for clean-up only.
 * - The compiler warns about this ("finally clause cannot complete normally") with -Xlint:finally.
 */
public final class Q8 {

    @SuppressWarnings("finally") // deliberately broken: this question is about this warning
    static int swallowsException() {
        try {
            throw new IllegalStateException("this exception is lost");
        } finally {
            return 42;
        }
    }

    public static void main(String[] args) {
        System.out.println("result: " + swallowsException()); // 42, and no exception
    }
}
