package support;

import java.io.IOException;
import java.lang.management.ManagementFactory;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Some libraries reach into JDK internals and need extra JVM flags. In a real app you'd put them in
 * the launch script, the Gradle run/test config, or IntelliJ's "VM options".
 *
 * So that every example and answer still works with a plain "Run", a main method can start with:
 * <pre>
 *     if (JvmFlags.relaunchWith(JvmFlags.AGRONA, MyClass.class, args)) {
 *         return;
 *     }
 * </pre>
 * If the flags are missing, this starts a child JVM with the flags added, runs the same class in it
 * (its output appears in the same console), and returns true so the parent can stop.
 * If the flags are already there (for example, you added them to IntelliJ's VM options), it does nothing.
 */
public final class JvmFlags {

    /** Agrona (and so Aeron and SBE) uses jdk.internal.misc.Unsafe for fast off-heap access. */
    public static final List<String> AGRONA = List.of(
            "--add-exports=java.base/jdk.internal.misc=ALL-UNNAMED");

    /** Chronicle's documented flags for Java 17/21 (see chronicle.software/chronicle-support-java-17). */
    public static final List<String> CHRONICLE = List.of(
            "--add-exports=java.base/jdk.internal.ref=ALL-UNNAMED",
            "--add-exports=java.base/sun.nio.ch=ALL-UNNAMED",
            "--add-exports=jdk.unsupported/sun.misc=ALL-UNNAMED",
            "--add-exports=jdk.compiler/com.sun.tools.javac.file=ALL-UNNAMED",
            "--add-opens=jdk.compiler/com.sun.tools.javac=ALL-UNNAMED",
            "--add-opens=java.base/java.lang=ALL-UNNAMED",
            "--add-opens=java.base/java.lang.reflect=ALL-UNNAMED",
            "--add-opens=java.base/java.io=ALL-UNNAMED",
            "--add-opens=java.base/java.util=ALL-UNNAMED",
            "--add-opens=java.base/java.nio=ALL-UNNAMED",
            "--add-opens=java.base/sun.nio.ch=ALL-UNNAMED");

    private static final String MARKER = "support.jvmflags.relaunched";

    private JvmFlags() {
    }

    /** Returns true if the program was re-run in a child JVM (the caller should then return). */
    public static boolean relaunchWith(List<String> flags, Class<?> mainClass, String... args) {
        List<String> current = ManagementFactory.getRuntimeMXBean().getInputArguments();
        if (Boolean.getBoolean(MARKER) || current.containsAll(flags)) {
            return false;                                   // already running with the flags
        }
        List<String> command = new ArrayList<>();
        command.add(Path.of(System.getProperty("java.home"), "bin", "java").toString());
        command.addAll(flags);
        command.add("-D" + MARKER + "=true");
        command.add("-cp");
        command.add(System.getProperty("java.class.path"));
        command.add(mainClass.getName());
        command.addAll(List.of(args));
        System.out.println("[restarting in a child JVM with: " + String.join(" ", flags) + "]");
        try {
            int exitCode = new ProcessBuilder(command).inheritIO().start().waitFor();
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

    /**
     * Mockito's inline mock maker needs a Java agent. Without this flag, Mockito attaches itself at
     * runtime and prints a warning, because JDK 21+ is phasing out agents that load themselves.
     * Mockito's documented fix is -javaagent pointing at the mockito-core jar. (In Gradle, tests get it
     * through a jvmArgs setting.) -Xshare:off hides a harmless class-sharing warning the agent causes.
     */
    public static List<String> mockitoAgent() {
        String jar = List.of(System.getProperty("java.class.path").split(java.io.File.pathSeparator)).stream()
                .filter(path -> Path.of(path).getFileName().toString().startsWith("mockito-core"))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("mockito-core is not on the classpath"));
        return List.of("-javaagent:" + jar, "-Xshare:off");
    }

    /** Both lists, for code that uses Chronicle and Agrona together. */
    public static List<String> chronicleAndAgrona() {
        List<String> all = new ArrayList<>(CHRONICLE);
        all.addAll(AGRONA);
        return List.copyOf(all);
    }
}
