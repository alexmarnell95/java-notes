package chroniclequeue.questions.answers;

import java.nio.file.Files;
import java.nio.file.Path;
import net.openhft.chronicle.queue.ChronicleQueue;
import net.openhft.chronicle.queue.ExcerptAppender;
import net.openhft.chronicle.queue.ExcerptTailer;
import net.openhft.chronicle.wire.DocumentContext;
import support.JvmFlags;

/**
 * Q2: Structured messages with documents.
 *
 * Each message (an EXCERPT) is a DOCUMENT of fields, written with Chronicle Wire, a format that is
 * binary on disk but self-describing (field names and types are stored, so dump() can print it).
 *
 *   appender.writeDocument(w -> w.write("symbol").text("VOD").write("qty").int64(100))
 *   try (DocumentContext dc = appender.writingDocument()) { dc.wire().write("symbol").text(...); }
 *       the same, but you can write in several steps. The message is committed when dc is closed.
 *   tailer.readDocument(r -> { String s = r.read("symbol").text(); ... })   returns false if nothing to read
 *   try (DocumentContext dc = tailer.readingDocument()) { if (dc.isPresent()) { ... } }
 *
 * Read fields in the order they were written. That's the fastest, and with field names, Wire can
 * also cope with fields being added or reordered.
 *
 * Remember:
 * - writeDocument for simple messages, writingDocument() in try-with-resources for step-by-step writes.
 * - Always check that a document is present before reading it.
 * - queue.dump() shows the queue's contents as readable YAML. Great for debugging.
 */
public final class Q2 {

    public static void main(String[] args) throws Exception {
        if (JvmFlags.relaunchWith(JvmFlags.CHRONICLE, Q2.class, args)) {
            return;
        }
        Path dir = Files.createTempDirectory("chronicle-q2");

        try (ChronicleQueue queue = ChronicleQueue.single(dir.toString())) {
            ExcerptAppender appender = queue.createAppender();
            appender.writeDocument(w -> w.write("symbol").text("VOD").write("qty").int64(100).write("price").float64(72.15));
            appender.writeDocument(w -> w.write("symbol").text("BARC").write("qty").int64(250).write("price").float64(155.4));
            try (DocumentContext dc = appender.writingDocument()) {          // step by step
                dc.wire().write("symbol").text("AZN");
                dc.wire().write("qty").int64(10);
                dc.wire().write("price").float64(10_420.0);
            }                                                                  // committed here

            ExcerptTailer tailer = queue.createTailer();
            boolean read;
            do {
                read = tailer.readDocument(r -> System.out.printf("%-5s %4d @ %,.2f%n",
                        r.read("symbol").text(), r.read("qty").int64(), r.read("price").float64()));
            } while (read);

            try (DocumentContext dc = tailer.readingDocument()) {
                System.out.println("anything else? " + dc.isPresent());
            }

            String dump = queue.dump();                                     // the whole queue, as text
            int start = dump.lastIndexOf("# position", dump.indexOf("symbol: VOD"));
            System.out.println("the messages in dump():");
            System.out.print(dump.substring(start, dump.indexOf("...", start)));
        }
        // VOD    100 @ 72.15
        // BARC   250 @ 155.40
        // AZN     10 @ 10,420.00
        // anything else? false
        // the messages in dump():
        // # position: 65808, header: 0
        // --- !!data #binary
        // symbol: VOD
        // qty: 100
        // price: 72.15
        // ... and the same for BARC and AZN (the positions may differ)
    }
}
