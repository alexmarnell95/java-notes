package chroniclequeue.questions.answers;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;
import net.openhft.chronicle.queue.ChronicleQueue;
import net.openhft.chronicle.queue.ExcerptAppender;
import net.openhft.chronicle.queue.ExcerptTailer;
import support.JvmFlags;

/**
 * Q1: What Chronicle Queue is: writing and reading text.
 *
 * Chronicle Queue is a PERSISTED, append-only journal of messages, stored in MEMORY-MAPPED files.
 * - Writing is just copying bytes into mapped memory (~ a microsecond or less). The OS writes them to
 *   disk in the background, so nothing waits for the disk.
 * - Messages are NEVER removed by reading. Any number of TAILERS (readers) each keep their own
 *   position, so you can replay everything from the start: after a restart, for debugging, or to
 *   rebuild state (EVENT SOURCING).
 * - Other PROCESSES on the same machine can read the same files at the same time, with microsecond
 *   latency, because they share the mapped memory.
 * - No broker, no server, no network: it's a library writing files.
 *
 * vs an in-memory queue (Agrona, Disruptor): it survives restarts, and it's readable by other
 * processes and by later replays. vs Kafka: no broker or network hop, so microseconds instead of
 * milliseconds, but it's single-machine (replication between machines is an Enterprise feature).
 *
 * Files: one .cq4 file per ROLL CYCLE (daily by default), plus a metadata file (.cq4t).
 *
 * Remember:
 * - ChronicleQueue.single(path), then createAppender() to write and createTailer() to read.
 * - Reading doesn't consume: messages stay until the files are deleted. Tailers are independent.
 * - Close the queue (try-with-resources). Old cycle files are deleted by your own housekeeping, not by Chronicle.
 */
public final class Q1 {

    public static void main(String[] args) throws Exception {
        if (JvmFlags.relaunchWith(JvmFlags.CHRONICLE, Q1.class, args)) {
            return;
        }
        Path dir = Files.createTempDirectory("chronicle-q1");

        try (ChronicleQueue queue = ChronicleQueue.single(dir.toString())) {
            ExcerptAppender appender = queue.createAppender();
            appender.writeText("hello");
            appender.writeText("chronicle");
            appender.writeText("queue");

            ExcerptTailer tailer = queue.createTailer();
            String text;
            while ((text = tailer.readText()) != null) {          // null = nothing more to read (for now)
                System.out.println("read: " + text);
            }
            ExcerptTailer second = queue.createTailer();           // an independent reader, from the start
            System.out.println("second tailer starts at: " + second.readText());
        }

        try (Stream<Path> files = Files.list(dir)) {
            files.forEach(f -> System.out.println("file: " + f.getFileName()));
        }

        try (ChronicleQueue reopened = ChronicleQueue.single(dir.toString())) {    // e.g. after a restart
            System.out.println("after reopening, first message: " + reopened.createTailer().readText());
        }
        // read: hello / read: chronicle / read: queue
        // second tailer starts at: hello
        // file: 20261215F.cq4 (today's date: F = the FAST_DAILY roll cycle) and file: metadata.cq4t
        // after reopening, first message: hello
    }
}
