package features.networking.examples;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * TCP is a stream of bytes with no message boundaries. One write can arrive as several reads, or several
 * writes as one read, depending on packet sizes and buffers. So the application has to mark where each message
 * ends ("framing"):
 *   length prefix   send the size first, then the body. Works for any data
 *   delimiter       end each message with a special byte, such as a newline. The data can't contain it
 *   fixed size      every message is the same length
 *
 * read(buffer) may return FEWER bytes than you asked for. readFully keeps going until it has them all.
 * (In-memory streams are used here, but it's the same with socket.getInputStream() and getOutputStream().)
 */
public final class MessageFramingExample {

    static void send(DataOutputStream out, byte[] body) throws IOException {
        out.writeInt(body.length);                       // 4 bytes: the length in BYTES, not characters
        out.write(body);
        out.flush();                                     // needed if the stream is buffered
    }

    static byte[] receive(DataInputStream in) throws IOException {
        int length = in.readInt();
        if (length < 0 || length > 1_000_000) {          // never trust a length from the network
            throw new IOException("bad length: " + length);
        }
        byte[] body = new byte[length];
        in.readFully(body);                              // exactly this many, or EOFException
        return body;
    }

    public static void main(String[] args) throws IOException {
        ByteArrayOutputStream wire = new ByteArrayOutputStream();
        DataOutputStream out = new DataOutputStream(wire);
        for (String text : List.of("hi", "", "£3")) {
            send(out, text.getBytes(StandardCharsets.UTF_8));
        }
        System.out.println(wire.size() + " bytes on the wire");  // 17 bytes on the wire: (4+2) + (4+0) + (4+3)

        DataInputStream in = new DataInputStream(new ByteArrayInputStream(wire.toByteArray()));
        for (int i = 0; i < 3; i++) {
            byte[] body = receive(in);
            System.out.println(body.length + " bytes: [" + new String(body, StandardCharsets.UTF_8) + "]");
        }
        // 2 bytes: [hi]
        // 0 bytes: []
        // 3 bytes: [£3]
    }
}
