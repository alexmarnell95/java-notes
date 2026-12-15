package agrona.questions.answers;

import java.nio.ByteBuffer;
import org.agrona.MutableDirectBuffer;
import org.agrona.concurrent.UnsafeBuffer;
import org.agrona.concurrent.ringbuffer.ManyToOneRingBuffer;
import org.agrona.concurrent.ringbuffer.RingBuffer;
import org.agrona.concurrent.ringbuffer.RingBufferDescriptor;
import support.JvmFlags;

/**
 * Q5: Ring buffers for binary messages.
 *
 * Q4's queues pass object references. A RING BUFFER passes BYTES: each message is copied into one
 * big, preallocated block of memory, with a small header (length and message type). Nothing is
 * allocated per message, the memory is contiguous (cache friendly), and because it's just memory, the
 * ring buffer can even live in a memory-mapped file shared between PROCESSES. Aeron's media driver
 * talks to clients this way.
 *
 * Sizing: the data area must be a POWER OF TWO, plus RingBufferDescriptor.TRAILER_LENGTH bytes at the
 * end for the head and tail counters. The largest message is capacity / 8.
 *
 * MESSAGE TYPE ID: an int stored with each message, so the reader knows how to decode it (like a
 * template id in SBE). Must be positive.
 *
 * Writing:
 *   write(typeId, srcBuffer, offset, length)   copies a message in. false if there's no room.
 *   tryClaim(typeId, length) -> index           reserves space. Encode DIRECTLY into buffer() at index,
 *   then commit(index)                          (or abort(index)). Zero copy, nothing in between.
 * Reading: read(handler) calls handler.onMessage(typeId, buffer, index, length) for each available
 * message, and returns how many it read.
 *
 * Remember:
 * - Ring buffer = bytes in a fixed block of memory. No allocation, and it can be shared between processes.
 * - Capacity = power of two + TRAILER_LENGTH.
 * - tryClaim/commit for zero-copy writes. Always commit or abort a claim, or the reader stalls.
 * - OneToOneRingBuffer (1 producer) or ManyToOneRingBuffer (many producers), and always 1 reader.
 */
public final class Q5 {

    static final int PRICE_UPDATE = 1;
    static final int TEXT = 2;

    public static void main(String[] args) throws InterruptedException {
        if (JvmFlags.relaunchWith(JvmFlags.AGRONA, Q5.class, args)) {
            return;
        }

        int capacity = 64 * 1024 + RingBufferDescriptor.TRAILER_LENGTH;
        RingBuffer ring = new ManyToOneRingBuffer(new UnsafeBuffer(ByteBuffer.allocateDirect(capacity)));
        System.out.println("capacity " + ring.capacity() + ", max message " + ring.maxMsgLength());   // capacity 65536, max message 8192

        int perProducer = 50_000;
        Runnable priceProducer = () -> {
            UnsafeBuffer message = new UnsafeBuffer(new byte[12]);       // reused for every message
            for (int i = 0; i < perProducer; i++) {
                message.putInt(0, i);
                message.putLong(4, 10_000L + i);
                while (!ring.write(PRICE_UPDATE, message, 0, 12)) {
                    Thread.onSpinWait();                                  // full: wait for the reader
                }
            }
        };
        Runnable textProducer = () -> {
            for (int i = 0; i < perProducer; i++) {
                String text = i % 10_000 == 0 ? "heartbeat " + i : "hi";
                int length = text.length();
                int index;
                while ((index = ring.tryClaim(TEXT, length)) <= 0) {      // reserve space
                    Thread.onSpinWait();
                }
                ring.buffer().putStringWithoutLengthAscii(index, text);    // write straight into the ring
                ring.commit(index);                                       // now the reader can see it
            }
        };

        Thread p1 = Thread.ofPlatform().start(priceProducer);
        Thread p2 = Thread.ofPlatform().start(textProducer);

        long[] counts = new long[3];
        long[] priceSum = new long[1];
        while (counts[PRICE_UPDATE] + counts[TEXT] < 2L * perProducer) {
            int read = ring.read((int typeId, MutableDirectBuffer buffer, int index, int length) -> {
                counts[typeId]++;
                if (typeId == PRICE_UPDATE) {
                    priceSum[0] += buffer.getLong(index + 4);
                } else if (length > 2) {
                    System.out.println("  text message: " + buffer.getStringWithoutLengthAscii(index, length));
                }
            });
            if (read == 0) {
                Thread.onSpinWait();
            }
        }
        p1.join();
        p2.join();

        long expectedSum = 0;
        for (int i = 0; i < perProducer; i++) {
            expectedSum += 10_000L + i;
        }
        System.out.printf("price updates %,d, text messages %,d, price sum correct? %b%n",
                counts[PRICE_UPDATE], counts[TEXT], priceSum[0] == expectedSum);
        // text message: heartbeat 0 ... heartbeat 40000 (5 lines)
        // price updates 50,000, text messages 50,000, price sum correct? true
    }
}
