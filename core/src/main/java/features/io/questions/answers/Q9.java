package features.io.questions.answers;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

/**
 * Q9: ByteBuffer and FileChannel.
 *
 *   capacity  total size, fixed when the buffer is created
 *   limit     end of the usable data: the first position you may NOT read or write
 *   position  where the next get or put happens
 *   Always:   0 <= position <= limit <= capacity
 *
 *   flip()    switch from WRITING to READING: limit = position, position = 0
 *   clear()   get ready to WRITE again: position = 0, limit = capacity (the data isn't erased)
 *   rewind()  re-read from the start: position = 0, limit unchanged
 *
 * Remember:
 * - The classic bug is forgetting flip() after putting data: the channel then writes from the current
 *   position to the limit, which is nothing (or garbage).
 * - ByteBuffer.allocateDirect() allocates outside the Java heap. It's faster for channel I/O and can't
 *   be moved by the GC, which is the basis of a lot of low-latency code (see low-latency/offheap).
 * - Byte order: big-endian by default. buffer.order(ByteOrder.LITTLE_ENDIAN) matches x86 and ARM.
 * - A channel may read or write fewer bytes than asked. Loop while buffer.hasRemaining().
 */
public final class Q9 {

    static void show(String label, ByteBuffer b) {
        System.out.printf("%-14s position=%d limit=%d capacity=%d%n", label, b.position(), b.limit(), b.capacity());
    }

    public static void main(String[] args) throws IOException {
        Path file = Files.createTempFile("io-q9", ".bin");
        try {
            ByteBuffer out = ByteBuffer.allocate(16);
            show("new", out);
            out.putLong(123_456_789L).putInt(42);
            show("after puts", out);
            out.flip();
            show("after flip", out);
            try (FileChannel channel = FileChannel.open(file, StandardOpenOption.WRITE)) {
                while (out.hasRemaining()) {
                    channel.write(out);
                }
            }

            ByteBuffer in = ByteBuffer.allocate(16);
            try (FileChannel channel = FileChannel.open(file, StandardOpenOption.READ)) {
                channel.read(in);
            }
            in.flip();
            System.out.println("read back: " + in.getLong() + ", " + in.getInt());
            in.clear();
            show("after clear", in);
        } finally {
            Files.deleteIfExists(file);
        }
    }
}
