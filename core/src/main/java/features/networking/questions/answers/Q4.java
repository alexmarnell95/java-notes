package features.networking.questions.answers;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

/**
 * Q4: Message framing over TCP.
 *
 * TCP delivers a stream of BYTES, not messages. The OS may split one write across several reads (a
 * partial read), or merge several writes into one read. So the receiver needs a way to find where each
 * message ends: that's FRAMING.
 *
 * Length prefix: write the length (4 bytes), then that many bytes. The reader reads exactly 4 bytes,
 * then exactly `length` bytes. readFully() loops until it has them all.
 * Other methods: a DELIMITER (e.g. newline, as with readLine; the payload then can't contain it), or
 * FIXED-SIZE messages.
 *
 * Remember:
 * - Never assume one write = one read on TCP. It works on localhost in tests and then breaks across a
 *   real network.
 * - InputStream.read(buffer) may return fewer bytes than you asked for. DataInputStream.readFully
 *   (or ByteBuffer loops) handle that.
 * - Validate the length you read (max size), so a corrupt or hostile peer can't make you allocate 2 GB.
 */
public final class Q4 {

    static void writeMessage(DataOutputStream out, String text) throws IOException {
        byte[] payload = text.getBytes(StandardCharsets.UTF_8);
        out.writeInt(payload.length);
        out.write(payload);
    }

    static String readMessage(DataInputStream in) throws IOException {
        int length = in.readInt();
        if (length < 0 || length > 1_000_000) {
            throw new IOException("bad frame length " + length);
        }
        byte[] payload = new byte[length];
        in.readFully(payload);                     // keeps reading until all `length` bytes arrive
        return new String(payload, StandardCharsets.UTF_8);
    }

    public static void main(String[] args) throws Exception {
        try (ServerSocket server = new ServerSocket(0, 50, InetAddress.getLoopbackAddress())) {
            Thread receiver = Thread.ofPlatform().start(() -> {
                try (Socket s = server.accept();
                     DataInputStream in = new DataInputStream(new BufferedInputStream(s.getInputStream()))) {
                    for (int i = 0; i < 3; i++) {
                        String msg = readMessage(in);
                        System.out.println("received " + msg.length() + " chars: " + (msg.length() > 20 ? msg.substring(0, 20) + "..." : msg));
                    }
                } catch (IOException e) {
                    System.out.println("receiver error: " + e.getMessage());
                }
            });

            try (Socket s = new Socket(InetAddress.getLoopbackAddress(), server.getLocalPort());
                 DataOutputStream out = new DataOutputStream(new BufferedOutputStream(s.getOutputStream()))) {
                writeMessage(out, "short");
                writeMessage(out, "x".repeat(100_000));     // bigger than one TCP segment
                writeMessage(out, "");                      // empty messages work too
                out.flush();                                // all three may arrive in one read, or many
            }
            receiver.join();
        }
    }
}
