package features.exceptions.questions.answers;

/**
 * Q4: try-with-resources.
 *
 * Resources are closed in REVERSE order of opening (b, then a), like taking things off a stack. They
 * are closed even when the body throws, and the closing happens BEFORE the catch block runs.
 *
 * Remember:
 * - Anything that implements AutoCloseable (or Closeable) can go in try (...). That includes streams,
 *   readers, sockets, JDBC connections, ExecutorService (Java 19+) and locks you wrap yourself.
 * - It replaces the old try/finally { if (x != null) x.close(); } boilerplate, and it handles an
 *   exception thrown by close() correctly (Q7).
 * - Closing order: reverse of opening. Timing: before catch and finally.
 */
public final class Q4 {

    static final class Resource implements AutoCloseable {
        private final String name;

        Resource(String name) {
            this.name = name;
            System.out.println("open " + name);
        }

        @Override
        public void close() {
            System.out.println("close " + name);
        }
    }

    public static void main(String[] args) {
        try (Resource a = new Resource("a"); Resource b = new Resource("b")) {
            System.out.println("using " + a.name + " and " + b.name);
            throw new IllegalStateException("boom");
        } catch (IllegalStateException e) {
            System.out.println("caught " + e.getMessage() + " (both already closed)");
        }
    }
}
