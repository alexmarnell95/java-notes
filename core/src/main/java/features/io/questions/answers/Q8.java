package features.io.questions.answers;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Q8: Binary data.
 *
 * Size: int 4 + double 8 + boolean 1 + writeUTF("hello") (2-byte length + 5 bytes) = 20 bytes. Binary is
 * compact, and fixed-size numbers don't need parsing.
 *
 * The file has no field names or types, just bytes. Reading in a different order (e.g. readDouble
 * first) silently reinterprets the bytes and gives you nonsense, or an EOFException. Both sides must
 * agree on the exact layout: that's a binary PROTOCOL or FORMAT.
 *
 * Remember:
 * - DataOutputStream writes big-endian (most significant byte first). ByteBuffer is also big-endian by
 *   default, but most CPUs are little-endian (Q9).
 * - Binary formats need a version or schema to evolve safely. That's what SBE, Protobuf and Avro provide.
 * - Avoid Java serialisation (ObjectOutputStream) for anything long-lived or untrusted: it's fragile
 *   and a well-known security risk.
 */
public final class Q8 {

    public static void main(String[] args) throws IOException {
        Path file = Files.createTempFile("io-q8", ".bin");
        try {
            try (DataOutputStream out = new DataOutputStream(new BufferedOutputStream(Files.newOutputStream(file)))) {
                out.writeInt(42);
                out.writeDouble(3.14);
                out.writeBoolean(true);
                out.writeUTF("hello");
            }
            System.out.println("file size: " + Files.size(file) + " bytes");

            try (DataInputStream in = new DataInputStream(new BufferedInputStream(Files.newInputStream(file)))) {
                System.out.println(in.readInt() + ", " + in.readDouble() + ", " + in.readBoolean() + ", " + in.readUTF());
            }
            try (DataInputStream in = new DataInputStream(Files.newInputStream(file))) {
                System.out.println("wrong order, readDouble first: " + in.readDouble()); // garbage
            }
        } finally {
            Files.deleteIfExists(file);
        }
    }
}
