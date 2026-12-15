package features.offheap.examples;

import java.io.IOException;
import java.nio.MappedByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

/**
 * Memory-map a file: writes go straight to the OS page cache, and any process mapping the file sees them.
 */
public final class MappedFileExample {

    public static void main(String[] args) throws IOException {
        Path file = Files.createTempFile("mapped", ".dat");
        try (FileChannel channel = FileChannel.open(file, StandardOpenOption.READ, StandardOpenOption.WRITE)) {
            MappedByteBuffer buffer = channel.map(FileChannel.MapMode.READ_WRITE, 0, 4_096);
            buffer.putLong(0, 42);                       // no write() call: just a memory store
            buffer.force();                              // optional: flush to disk now
            System.out.println("read back: " + buffer.getLong(0));   // read back: 42
        }
    }
}
