package chroniclequeue.questions.answers;

import java.nio.file.Files;
import java.nio.file.Path;
import net.openhft.chronicle.queue.ChronicleQueue;
import net.openhft.chronicle.queue.ExcerptAppender;
import net.openhft.chronicle.queue.ExcerptTailer;
import net.openhft.chronicle.queue.TailerDirection;
import support.JvmFlags;

/**
 * Q4: Indexes, replay and named tailers.
 *
 * Every message has a 64-bit INDEX: the CYCLE (which roll-cycle file, e.g. which day) in the high bits,
 * and the SEQUENCE number within that cycle in the low bits. Indexes always increase, but they're NOT
 * 0, 1, 2... Use queue.rollCycle().toCycle(index) and toSequenceNumber(index) to split one up.
 *   appender.lastIndexAppended()     the index of the message just written. Store it to find it again.
 *   tailer.moveToIndex(index)        jump straight to that message (an indexed lookup, not a scan)
 *   tailer.toStart() / toEnd()       from the first message / only messages written from now on
 *   tailer.direction(BACKWARD)       read backwards, e.g. "the last 10 messages"
 *
 * NAMED TAILER: queue.createTailer("risk") stores its position IN THE QUEUE. After a restart, it carries
 * on from where it stopped, instead of reprocessing everything or missing messages. (An unnamed tailer
 * starts at the beginning every time.)
 *
 * Remember:
 * - Index = cycle + sequence. Keep indexes to jump back to a message, e.g. "replay from the start of the
 *   failed batch".
 * - toEnd() for "only new messages", toStart() for full replay, moveToIndex() for a specific point.
 * - Named tailers survive restarts. Unnamed tailers start from the beginning.
 */
public final class Q4 {

    public static void main(String[] args) throws Exception {
        if (JvmFlags.relaunchWith(JvmFlags.CHRONICLE, Q4.class, args)) {
            return;
        }
        Path dir = Files.createTempDirectory("chronicle-q4");
        long thirdIndex;

        try (ChronicleQueue queue = ChronicleQueue.single(dir.toString())) {
            ExcerptAppender appender = queue.createAppender();
            long[] indexes = new long[5];
            for (int i = 0; i < 5; i++) {
                appender.writeText("message " + i);
                indexes[i] = appender.lastIndexAppended();
            }
            thirdIndex = indexes[2];
            System.out.printf("index of message 2: %d = 0x%x (cycle %d, sequence %d)%n", thirdIndex, thirdIndex,
                    queue.rollCycle().toCycle(thirdIndex), queue.rollCycle().toSequenceNumber(thirdIndex));

            ExcerptTailer tailer = queue.createTailer();
            tailer.moveToIndex(thirdIndex);
            System.out.println("moveToIndex: " + tailer.readText());                 // message 2

            ExcerptTailer backwards = queue.createTailer().direction(TailerDirection.BACKWARD).toEnd();
            System.out.println("backwards: " + backwards.readText() + ", " + backwards.readText());   // message 4, message 3

            ExcerptTailer onlyNew = queue.createTailer().toEnd();
            System.out.println("toEnd, before any new message: " + onlyNew.readText());   // null
            appender.writeText("message 5");
            System.out.println("toEnd, after: " + onlyNew.readText());                     // message 5

            ExcerptTailer risk = queue.createTailer("risk");                                // named
            System.out.println("risk tailer reads: " + risk.readText() + ", " + risk.readText());   // message 0, message 1
        }

        try (ChronicleQueue queue = ChronicleQueue.single(dir.toString())) {               // "after a restart"
            System.out.println("after restart, risk tailer continues with: " + queue.createTailer("risk").readText());   // message 2
            System.out.println("an unnamed tailer starts again at: " + queue.createTailer().readText());               // message 0
        }
    }
}
