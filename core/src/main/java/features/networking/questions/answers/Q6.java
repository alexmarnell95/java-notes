package features.networking.questions.answers;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.SocketTimeoutException;
import java.nio.charset.StandardCharsets;

/**
 * Q6: UDP with timeouts and retries.
 *
 * UDP itself never resends or acknowledges anything. If a request or reply is lost, nobody is told. So
 * the APPLICATION must detect loss (a timeout) and recover (retry). It may also need to spot duplicates,
 * since a "lost" reply might just have been slow, and the retry then produces a second reply.
 *
 * Remember:
 * - socket.setSoTimeout(ms) makes receive() throw SocketTimeoutException instead of waiting for ever.
 * - Retry with a limit, and usually with backoff (a longer wait each time).
 * - Put a sequence number or request id in each message, so replies can be matched to requests.
 * - Protocols that make UDP reliable: QUIC (HTTP/3), Aeron, and many market-data gap-fill schemes.
 */
public final class Q6 {

    public static void main(String[] args) throws Exception {
        InetAddress loopback = InetAddress.getLoopbackAddress();
        try (DatagramSocket server = new DatagramSocket(new InetSocketAddress(loopback, 0));
             DatagramSocket client = new DatagramSocket(new InetSocketAddress(loopback, 0))) {

            Thread serverThread = Thread.ofPlatform().start(() -> {
                byte[] buf = new byte[512];
                int requests = 0;
                try {
                    while (true) {
                        DatagramPacket req = new DatagramPacket(buf, buf.length);
                        server.receive(req);
                        requests++;
                        if (requests <= 2) {
                            System.out.println("  server: dropping request " + requests);
                            continue;                                  // simulate packet loss
                        }
                        byte[] reply = "pong".getBytes(StandardCharsets.UTF_8);
                        server.send(new DatagramPacket(reply, reply.length, req.getSocketAddress()));
                        return;
                    }
                } catch (IOException e) {
                    // socket closed
                }
            });

            client.setSoTimeout(200);
            byte[] ping = "ping".getBytes(StandardCharsets.UTF_8);
            String reply = null;
            for (int attempt = 1; attempt <= 3 && reply == null; attempt++) {
                client.send(new DatagramPacket(ping, ping.length, loopback, server.getLocalPort()));
                try {
                    DatagramPacket packet = new DatagramPacket(new byte[512], 512);
                    client.receive(packet);
                    reply = new String(packet.getData(), 0, packet.getLength(), StandardCharsets.UTF_8);
                    System.out.println("attempt " + attempt + ": got " + reply);
                } catch (SocketTimeoutException e) {
                    System.out.println("attempt " + attempt + ": timed out");
                }
            }
            serverThread.join();
        }
    }
}
