package features.jvm.examples;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import jdk.jfr.Recording;
import jdk.jfr.consumer.RecordedEvent;
import jdk.jfr.consumer.RecordingFile;

/**
 * Which tool, when?
 *   jcmd <pid> Thread.print      stuck or deadlocked: what is every thread doing?
 *   jcmd <pid> GC.heap_info      how full is the heap?
 *   jcmd <pid> GC.class_histogram   which classes use the most memory?
 *   jcmd <pid> GC.heap_dump f    find a leak (pauses the program, and the file is as big as the heap)
 *   Java Flight Recorder (JFR)   slow, and you don't know why: records CPU, locks, GC and I/O with little cost,
 *                                even in production. Open the file in JDK Mission Control
 *
 * jcmd with no arguments lists the running JVMs and their pids. JFR can also be started from the command line:
 * java -XX:StartFlightRecording=duration=60s,filename=app.jfr ...
 */
public final class DiagnosticsExample {

    static List<String> jcmd(String... command) throws IOException, InterruptedException {
        List<String> full = new ArrayList<>();
        full.add(Path.of(System.getProperty("java.home"), "bin", "jcmd").toString()); // Windows adds .exe itself
        full.add(String.valueOf(ProcessHandle.current().pid()));                      // this JVM
        full.addAll(List.of(command));

        // Send the output to a file, not a pipe. For some commands the JVM pauses all of its threads, including the one
        // that would be reading the pipe. With a lot of output the pipe fills up, and both sides wait for ever.
        Path output = Files.createTempFile("jcmd", ".txt");
        try {
            new ProcessBuilder(full).redirectErrorStream(true).redirectOutput(output.toFile()).start().waitFor();
            return Files.readAllLines(output);
        } finally {
            Files.delete(output);
        }
    }

    public static void main(String[] args) throws IOException, InterruptedException {
        jcmd("VM.uptime").forEach(System.out::println);
        jcmd("GC.class_histogram").stream().limit(6).forEach(System.out::println);
        System.out.println("main is in the thread dump: "
                + jcmd("Thread.print").stream().anyMatch(line -> line.startsWith("\"main\""))); // main is in the thread dump: true

        Path file = Files.createTempFile("example", ".jfr");
        try (Recording recording = new Recording()) {
            recording.enable("jdk.ThreadSleep").withoutThreshold();   // record every sleep, however short
            recording.start();
            Thread.sleep(20);
            recording.stop();
            recording.dump(file);
        }
        for (RecordedEvent event : RecordingFile.readAllEvents(file)) {
            System.out.println(event.getEventType().getName() + " " + event.getDuration().toMillis() + " ms");
        }
        Files.delete(file);
    }
}
