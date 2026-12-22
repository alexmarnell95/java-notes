package features.exceptions.examples;

/**
 * If the body of a try-with-resources throws, and then close() throws too, the BODY's exception is the one
 * you catch. The one from close() isn't lost: it's attached, and getSuppressed() returns it.
 */
public final class SuppressedExceptionsExample {

    static final class StickyDrawer implements AutoCloseable {
        @Override
        public void close() {
            throw new IllegalStateException("drawer is stuck");
        }
    }

    public static void main(String[] args) {
        try (StickyDrawer _ = new StickyDrawer()) {
            throw new IllegalArgumentException("wrong key");
        } catch (RuntimeException e) {
            System.out.println("caught:     " + e.getMessage());         // caught:     wrong key
            for (Throwable suppressed : e.getSuppressed()) {
                System.out.println("suppressed: " + suppressed.getMessage()); // suppressed: drawer is stuck
            }
        }
    }
}
