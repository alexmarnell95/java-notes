package features.exceptions.questions.answers;

/**
 * Q1: Checked vs unchecked.
 *
 *                Throwable
 *               /         \
 *           Error          Exception                      <- checked (except RuntimeException)
 *   (OutOfMemoryError,    /          \
 *    StackOverflowError)  IOException  RuntimeException   <- unchecked
 *                         SQLException  (NullPointerException, IllegalArgumentException,
 *                                        IllegalStateException, IndexOutOfBoundsException)
 *
 * CHECKED: the compiler forces you to either catch it or declare it with `throws`. These are for problems
 * a correct program can still hit and might recover from: a missing file, a network failure.
 * UNCHECKED (RuntimeException and its subclasses): no compiler checks. These usually mean a BUG: a null
 * where there shouldn't be one, a bad argument, an index out of range.
 * ERROR: something has gone seriously wrong in the JVM itself (out of memory, stack overflow). Don't catch it.
 *
 * Remember:
 * - Checked = Exception but not RuntimeException. Unchecked = RuntimeException and Error.
 * - Checked means "the caller should plan for this". Unchecked means "fix the code".
 * - Never catch Throwable or Error in normal code.
 */
public final class Q1 {

    static void checked() throws java.io.IOException { // must be declared...
        throw new java.io.IOException("disk unavailable");
    }

    static void unchecked() {                          // ...but this needn't be
        throw new IllegalArgumentException("bad input");
    }

    public static void main(String[] args) {
        try {
            checked();                                 // won't compile without this try/catch (or a throws clause)
        } catch (java.io.IOException e) {
            System.out.println("checked: " + e.getMessage());
        }
        try {
            unchecked();
        } catch (IllegalArgumentException e) {
            System.out.println("unchecked: " + e.getMessage());
        }
    }
}
