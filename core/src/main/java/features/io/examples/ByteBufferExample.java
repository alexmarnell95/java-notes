package features.io.examples;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

/**
 * ByteBuffer: a fixed block of bytes with a cursor.
 *   capacity  the total size: never changes
 *   position  where the next put or get happens
 *   limit     where you must stop
 *
 *   flip()    after writing, get ready to read what you wrote: limit = position, position = 0
 *   clear()   get ready to write again: position = 0, limit = capacity (the old bytes aren't erased)
 *
 * A FileChannel moves whole buffers to and from a file. Forgetting to flip is the classic mistake: you'd
 * write out the empty part after your data.
 */
public final class ByteBufferExample {

    static String state(ByteBuffer b) {
        return "position " + b.position() + ", limit " + b.limit() + ", capacity " + b.capacity();
    }

    public static void main(String[] args) throws IOException {
        ByteBuffer buffer = ByteBuffer.allocate(32);       // or allocateDirect(32) for off-heap
        buffer.putInt(7).putDouble(2.5);                   // 4 + 8 bytes
        System.out.println(state(buffer));                 // position 12, limit 32, capacity 32
        buffer.flip();
        System.out.println(state(buffer));                 // position 0, limit 12, capacity 32

        Path file = Files.createTempFile("example", ".bin");
        try (FileChannel channel = FileChannel.open(file, StandardOpenOption.WRITE)) {
            while (buffer.hasRemaining()) {
                channel.write(buffer);                     // may write only part, so loop
            }
        }
        buffer.clear();
        System.out.println(state(buffer));                 // position 0, limit 32, capacity 32

        try (FileChannel channel = FileChannel.open(file, StandardOpenOption.READ)) {
            channel.read(buffer);                          // from the channel INTO the buffer
        }
        buffer.flip();                                     // we've been filling it, so flip before reading
        System.out.println(buffer.getInt() + " " + buffer.getDouble()); // 7 2.5
        System.out.println(buffer.remaining());            // 0: a further get would throw BufferUnderflowException
        Files.delete(file);
    }
}
