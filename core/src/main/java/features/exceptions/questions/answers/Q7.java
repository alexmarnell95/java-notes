package features.exceptions.questions.answers;

/**
 * Q7: Suppressed exceptions.
 *
 * The BODY's exception reaches the catch. The exception from close() isn't lost: it's attached to the
 * body's exception as a SUPPRESSED exception, and you can read it with getSuppressed().
 *
 * Remember:
 * - In try-with-resources, the primary exception is the one from the body. Exceptions from close() are
 *   added to it with addSuppressed().
 * - With the old try/finally approach, an exception thrown in finally REPLACES the original one, so you
 *   lose the real cause. This is one reason try-with-resources is better.
 * - Stack traces print suppressed exceptions under a "Suppressed:" heading.
 */
public final class Q7 {

    static final class FaultyResource implements AutoCloseable {
        @Override
        public void close() {
            throw new IllegalStateException("close failed");
        }
    }

    public static void main(String[] args) {
        try (FaultyResource _ = new FaultyResource()) { // _ = an unnamed variable (Java 22+): we never use it
            throw new RuntimeException("body failed");
        } catch (RuntimeException e) {
            System.out.println("caught:     " + e.getMessage());           // body failed
            for (Throwable suppressed : e.getSuppressed()) {
                System.out.println("suppressed: " + suppressed.getMessage()); // close failed
            }
        }
    }
}
