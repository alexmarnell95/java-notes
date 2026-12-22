package features.jvm.examples;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * Start a second JVM with its own flags, and read what it prints. Useful for trying out memory settings, or
 * anything that might crash, without affecting this program.
 *
 *   -Xmx64m                     maximum heap
 *   -Xms64m                     starting heap. Servers set it equal to -Xmx, so the heap never has to resize
 *   -Xss512k                    stack size for each thread: bigger = deeper recursion
 *   -XX:MaxRAMPercentage=50     maximum heap as a share of the memory available. Best in containers: it adjusts
 *                               when the container's limit changes
 *
 * -X flags go BEFORE the class name. Anything after it is passed to main as args.
 */
public final class ChildJvmExample {

    /** What the child runs: fill a small heap, and say what happened. */
    static final class Child {
        public static void main(String[] args) {
            System.out.println("max heap " + Runtime.getRuntime().maxMemory() / (1024 * 1024) + " MB, args " + List.of(args));
            List<int[]> kept = new ArrayList<>();                // kept in a list, so nothing can be collected
            try {
                while (true) {
                    kept.add(new int[250_000]);                  // 1 MB each
                }
            } catch (OutOfMemoryError e) {
                int count = kept.size();
                kept.clear();                                    // free some memory first, so println has room to work
                System.out.println("full after some arrays: " + (count > 0) + ", " + e.getMessage());
            }
        }
    }

    static List<String> run(List<String> flags, Class<?> mainClass, String... args) throws IOException, InterruptedException {
        List<String> command = new ArrayList<>();
        command.add(ProcessHandle.current().info().command().orElse("java"));  // the java we're running on
        command.addAll(flags);
        command.addAll(List.of("-cp", System.getProperty("java.class.path"), mainClass.getName()));
        command.addAll(List.of(args));

        Process process = new ProcessBuilder(command).redirectErrorStream(true).start(); // errors in the same stream
        List<String> output;
        try (BufferedReader reader = process.inputReader()) {
            output = reader.lines().toList();                    // read BEFORE waitFor: a full pipe would hang the child
        }
        process.waitFor();
        return output;
    }

    public static void main(String[] args) throws IOException, InterruptedException {
        run(List.of("-Xmx32m", "-XX:+UseSerialGC"), Child.class, "hi").forEach(System.out::println);
        // max heap 31 MB, args [hi]        (Serial reports a little less than -Xmx)
        // full after some arrays: true, Java heap space
    }
}
