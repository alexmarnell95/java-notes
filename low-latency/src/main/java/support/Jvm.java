package support;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.lang.management.ManagementFactory;
import java.nio.charset.Charset;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * Helpers for answers that need JVM flags, or that compare runs with different flags.
 *
 * relaunchWith: "run me with these flags". The same idea as libraries' support.JvmFlags:
 * <pre>
 *     if (Jvm.relaunchWith(List.of("-XX:+UseZGC"), MyClass.class, args)) {
 *         return;
 *     }
 * </pre>
 * runAndCapture: "run that class with these flags and give me its output". Used to compare, say, the
 * same program with escape analysis on and off, or to read -Xlog:gc and -XX:+PrintCompilation output.
 *
 * In real life these flags go on the java command line, or in IntelliJ's "VM options".
 */
public final class Jvm {

    private static final String MARKER = "support.jvm.child";

    private Jvm() {
    }

    /** True when running inside a child JVM started by this class. */
    public static boolean isChild() {
        return Boolean.getBoolean(MARKER);
    }

    /** Re-runs mainClass in a child JVM with the flags (output in the same console). Returns true if it did. */
    public static boolean relaunchWith(List<String> flags, Class<?> mainClass, String... args) {
        List<String> current = ManagementFactory.getRuntimeMXBean().getInputArguments();
        if (isChild() || current.containsAll(flags)) {
            return false;
        }
        System.out.println("[restarting in a child JVM with: " + String.join(" ", flags) + "]");
        try {
            int exitCode = new ProcessBuilder(command(flags, mainClass, args)).inheritIO().start().waitFor();
            if (exitCode != 0) {
                System.exit(exitCode);
            }
        } catch (IOException e) {
            throw new IllegalStateException("could not start a child JVM", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return true;
    }

    /** Runs mainClass in a child JVM with the flags, and returns everything it printed (stdout and stderr). */
    public static List<String> runAndCapture(Class<?> mainClass, List<String> flags, String... args) {
        List<String> lines = new ArrayList<>();
        try {
            Process process = new ProcessBuilder(command(flags, mainClass, args)).redirectErrorStream(true).start();
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream(), Charset.defaultCharset()))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    lines.add(line);
                }
            }
            if (!process.waitFor(5, TimeUnit.MINUTES)) {
                process.destroyForcibly();
                throw new IllegalStateException("child JVM timed out");
            }
        } catch (IOException e) {
            throw new IllegalStateException("could not start a child JVM", e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return lines;
    }

    private static final com.sun.management.ThreadMXBean THREADS =
            (com.sun.management.ThreadMXBean) ManagementFactory.getThreadMXBean();

    /** Bytes allocated on the heap by the current thread so far (compare before and after). */
    public static long allocatedBytes() {
        return THREADS.getCurrentThreadAllocatedBytes();
    }

    /** Bytes allocated on the heap by another thread so far (it must be alive). */
    public static long allocatedBytes(Thread thread) {
        return THREADS.getThreadAllocatedBytes(thread.threadId());
    }

    private static List<String> command(List<String> flags, Class<?> mainClass, String... args) {
        List<String> command = new ArrayList<>();
        command.add(Path.of(System.getProperty("java.home"), "bin", "java").toString());
        command.addAll(flags);
        command.add("-D" + MARKER + "=true");
        command.add("-cp");
        command.add(System.getProperty("java.class.path"));
        command.add(mainClass.getName());
        command.addAll(List.of(args));
        return command;
    }
}
