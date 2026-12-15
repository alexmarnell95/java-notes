package chroniclequeue.examples;

import java.nio.file.Files;
import net.openhft.chronicle.queue.ChronicleQueue;
import net.openhft.chronicle.queue.ExcerptTailer;
import support.JvmFlags;

/**
 * Write messages with an appender, read them with a tailer. They stay in the files after reading.
 */
public final class AppendAndTailExample {

    public static void main(String[] args) throws Exception {
        if (JvmFlags.relaunchWith(JvmFlags.CHRONICLE, AppendAndTailExample.class, args)) {
            return;
        }
        String dir = Files.createTempDirectory("chronicle-example").toString();
        try (ChronicleQueue queue = ChronicleQueue.single(dir)) {
            queue.createAppender().writeText("first");
            queue.createAppender().writeText("second");

            ExcerptTailer tailer = queue.createTailer();
            for (String text; (text = tailer.readText()) != null; ) {
                System.out.println(text);                       // first / second
            }
        }
    }
}
