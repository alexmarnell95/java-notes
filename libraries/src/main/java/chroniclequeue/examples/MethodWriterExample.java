package chroniclequeue.examples;

import java.nio.file.Files;
import net.openhft.chronicle.bytes.MethodReader;
import net.openhft.chronicle.queue.ChronicleQueue;
import support.JvmFlags;

/**
 * Messages as interface calls: a method writer records them, a method reader replays them.
 */
public final class MethodWriterExample {

    public interface Greetings {
        void hello(String name);
    }

    public static void main(String[] args) throws Exception {
        if (JvmFlags.relaunchWith(JvmFlags.CHRONICLE, MethodWriterExample.class, args)) {
            return;
        }
        String dir = Files.createTempDirectory("chronicle-example").toString();
        try (ChronicleQueue queue = ChronicleQueue.single(dir)) {
            Greetings writer = queue.createAppender().methodWriter(Greetings.class);
            writer.hello("Alice");
            writer.hello("Bob");

            MethodReader reader = queue.createTailer().methodReader((Greetings) name -> System.out.println("Hello, " + name));
            while (reader.readOne()) {
                // Hello, Alice / Hello, Bob
            }
        }
    }
}
