package features.io.examples;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.EOFException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * DataOutputStream / DataInputStream: write and read primitives as raw bytes.
 *
 *   byte, boolean 1    short, char 2    int, float 4    long, double 8
 *   writeUTF      2 for the length + the characters' bytes (1 each for plain English)
 *
 * The bytes hold no names or types, so you must read in EXACTLY the same order. In the wrong order you usually
 * get nonsense values rather than an exception.
 */
public final class DataStreamsExample {

    public static void main(String[] args) throws IOException {
        Path file = Files.createTempFile("example", ".bin");
        try (DataOutputStream out = new DataOutputStream(Files.newOutputStream(file))) {
            out.writeShort(7);            // 2
            out.writeLong(9_000_000_000L); // 8
            out.writeUTF("cat");          // 2 + 3
        }
        System.out.println(Files.size(file) + " bytes");         // 15 bytes

        try (DataInputStream in = new DataInputStream(Files.newInputStream(file))) {
            System.out.println(in.readShort() + " " + in.readLong() + " " + in.readUTF()); // 7 9000000000 cat
            try {
                in.readByte();
            } catch (EOFException e) {
                System.out.println("nothing left");              // nothing left
            }
        }
        try (DataInputStream in = new DataInputStream(Files.newInputStream(file))) {
            System.out.println(in.readLong() == 9_000_000_000L); // false: these 8 bytes are the short + part of the long
        }
        Files.delete(file);
    }
}
