package features.jvm.questions.answers;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import jdk.jfr.Recording;
import jdk.jfr.consumer.RecordedEvent;
import jdk.jfr.consumer.RecordingFile;

/**
 * Q10: Diagnostic tools: jcmd, thread dumps, JFR.
 *
 *   jps                        list running JVMs and their process ids (pids)
 *   jcmd <pid> help            list the commands that JVM supports
 *   jcmd <pid> VM.flags        effective JVM flags
 *   jcmd <pid> Thread.print    thread dump: what every thread is doing. For hangs, deadlocks, high CPU.
 *   jcmd <pid> GC.heap_info    heap usage by generation
 *   jcmd <pid> GC.heap_dump f  full heap dump, for memory leaks (Q9)
 *   jstat -gc <pid> 1000       live GC statistics, once a second
 *   JFR                        Java Flight Recorder: a low-overhead (~1%) recording of CPU samples,
 *                              allocations, locks, GC and I/O. Safe to run in PRODUCTION. Open the
 *                              file in JDK Mission Control.
 *     start: java -XX:StartFlightRecording=duration=60s,filename=app.jfr ...
 *        or: jcmd <pid> JFR.start duration=60s filename=app.jfr
 *
 * Remember:
 * - App hangs or is slow -> take 2-3 thread dumps a few seconds apart and compare them.
 *   Memory grows -> GC log, then a heap dump. "Why is it slow?" -> a JFR recording.
 * - All of these ship with the JDK: nothing to install.
 */
public final class Q10 {

    static List<String> jcmd(String... command) {
        Path javaHome = Path.of(System.getProperty("java.home"));
        Path jcmd = javaHome.resolve("bin").resolve(System.getProperty("os.name").startsWith("Windows") ? "jcmd.exe" : "jcmd");
        List<String> cmd = new ArrayList<>(List.of(jcmd.toString(), String.valueOf(ProcessHandle.current().pid())));
        cmd.addAll(List.of(command));
        try {
            Process p = new ProcessBuilder(cmd).redirectErrorStream(true).start();
            List<String> lines = new ArrayList<>();
            try (BufferedReader r = new BufferedReader(new InputStreamReader(p.getInputStream()))) {
                String line;
                while ((line = r.readLine()) != null) {
                    lines.add(line);
                }
            }
            p.waitFor();
            return lines;
        } catch (IOException e) {
            return List.of("could not run jcmd: " + e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return List.of();
        }
    }

    public static void main(String[] args) throws Exception {
        System.out.println("--- VM.version");
        jcmd("VM.version").stream().skip(1).limit(2).forEach(System.out::println);
        System.out.println("--- VM.flags (first 150 chars)");
        jcmd("VM.flags").stream().skip(1).findFirst().ifPresent(l -> System.out.println(l.substring(0, Math.min(150, l.length())) + "..."));
        System.out.println("--- Thread.print: thread count");
        System.out.println(jcmd("Thread.print").stream().filter(l -> l.startsWith("\"")).count() + " threads");
        System.out.println("--- GC.heap_info");
        jcmd("GC.heap_info").stream().skip(1).limit(2).forEach(System.out::println);

        Path jfrFile = Files.createTempFile("q10", ".jfr");
        try (Recording recording = new Recording()) {
            recording.enable("jdk.GarbageCollection");
            recording.enable("jdk.ThreadSleep");
            recording.start();
            for (int i = 0; i < 50; i++) {
                byte[] garbage = new byte[1_000_000];
                garbage[0] = 1;
            }
            System.gc();
            Thread.sleep(20);
            recording.stop();
            recording.dump(jfrFile);
        }
        System.out.println("--- JFR events");
        for (RecordedEvent event : RecordingFile.readAllEvents(jfrFile)) {
            System.out.println(event.getEventType().getName() + " lasting " + event.getDuration().toMillis() + " ms");
        }
        Files.deleteIfExists(jfrFile);
    }
}
