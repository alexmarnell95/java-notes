package features.jvm.questions.answers;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

/**
 * Q4: StackOverflowError vs OutOfMemoryError.
 *
 * StackOverflowError: one THREAD'S STACK is full, usually from recursion that never stops (a missing or
 * wrong base case), or recursion that's legitimately very deep. Its size is set by -Xss.
 * OutOfMemoryError: the HEAP (or metaspace, or direct memory, or native memory for threads) can't
 * satisfy an allocation, even after garbage collection. The message tells you which area:
 * "Java heap space", "Metaspace", "Direct buffer memory", "unable to create native thread",
 * "GC overhead limit exceeded".
 *
 * Catching them: no, in normal code. They're Errors: the JVM may be in a bad state, and other threads
 * may fail too. Let the process die and restart it, with -XX:+HeapDumpOnOutOfMemoryError to capture
 * the evidence. The only exception is a framework at the very top level that logs the error before exiting.
 *
 * Remember:
 * - SOE = stack (per thread, -Xss). OOM = heap or another memory area (check the message).
 * - Production flags: -XX:+HeapDumpOnOutOfMemoryError -XX:HeapDumpPath=/some/dir, plus
 *   -XX:+ExitOnOutOfMemoryError so a container restarts the app.
 */
public final class Q4 {

    private static int depth;

    static void recurse() {
        depth++;
        recurse();
    }

    /** Runs in the child JVM started with -Xmx16m. */
    public static final class FillHeap {
        public static void main(String[] args) {
            List<long[]> hog = new ArrayList<>();
            try {
                while (true) {
                    hog.add(new long[100_000]);   // about 800 KB each
                }
            } catch (OutOfMemoryError e) {
                int chunks = hog.size();
                hog.clear();                      // free the memory so printing works
                System.out.println("OutOfMemoryError: " + e.getMessage() + " after " + chunks + " chunks");
            }
        }
    }

    /** Starts a new JVM with the given flags, runs mainClass in it, and returns its output lines. */
    public static List<String> runJava(List<String> jvmFlags, Class<?> mainClass, String... args) {
        List<String> command = new ArrayList<>();
        command.add(ProcessHandle.current().info().command().orElse("java"));
        command.addAll(jvmFlags);
        command.add("-cp");
        command.add(System.getProperty("java.class.path"));
        command.add(mainClass.getName());
        command.addAll(List.of(args));
        try {
            Process process = new ProcessBuilder(command).redirectErrorStream(true).start();
            List<String> lines = new ArrayList<>();
            try (BufferedReader out = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
                String line;
                while ((line = out.readLine()) != null) {
                    lines.add(line);
                }
            }
            process.waitFor();
            return lines;
        } catch (IOException e) {
            throw new IllegalStateException("could not start a JVM", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException(e);
        }
    }

    public static void main(String[] args) {
        try {
            recurse();
        } catch (StackOverflowError e) {
            System.out.println("StackOverflowError at depth " + depth);
        }
        runJava(List.of("-Xmx16m"), FillHeap.class).forEach(line -> System.out.println("[child -Xmx16m] " + line));
    }
}
