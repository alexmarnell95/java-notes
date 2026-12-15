package agrona.examples;

import java.nio.ByteBuffer;
import org.agrona.concurrent.UnsafeBuffer;
import org.agrona.concurrent.ringbuffer.OneToOneRingBuffer;
import org.agrona.concurrent.ringbuffer.RingBufferDescriptor;
import support.JvmFlags;

/**
 * Write binary messages into a ring buffer, then read them with a handler.
 */
public final class RingBufferExample {

    public static void main(String[] args) {
        if (JvmFlags.relaunchWith(JvmFlags.AGRONA, RingBufferExample.class, args)) {
            return;
        }
        int capacity = 4096 + RingBufferDescriptor.TRAILER_LENGTH;        // power of two + trailer
        // a direct ByteBuffer: aligned memory, which the ring buffer's atomic operations need (a byte[] isn't aligned)
        OneToOneRingBuffer ring = new OneToOneRingBuffer(new UnsafeBuffer(ByteBuffer.allocateDirect(capacity)));

        UnsafeBuffer message = new UnsafeBuffer(new byte[8]);
        for (long i = 1; i <= 3; i++) {
            message.putLong(0, i * 100);
            ring.write(1, message, 0, 8);                                  // type id 1, 8 bytes
        }

        int read = ring.read((typeId, buffer, index, length) ->
                System.out.println("type " + typeId + ", value " + buffer.getLong(index)));
        System.out.println(read + " messages read");
        // type 1, value 100 / type 1, value 200 / type 1, value 300 / 3 messages read
    }
}
