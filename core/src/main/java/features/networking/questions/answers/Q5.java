package features.networking.questions.answers;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

/**
 * Q5: UDP datagrams.
 *
 * There's no connection: each send() is an independent DATAGRAM to an address. One send = one receive,
 * so message boundaries are kept. Unlike TCP, nothing guarantees it arrives at all, or arrives in order.
 *
 * Receive buffer too small: the datagram is TRUNCATED. The extra bytes are silently thrown away, and
 * packet.getLength() tells you how much you actually got.
 *
 * Remember:
 * - Maximum UDP payload: 65,507 bytes. But anything over the network's MTU (about 1,472 bytes on
 *   ethernet) gets fragmented, and losing ONE fragment loses the whole datagram. Keep datagrams under
 *   about 1,400 bytes.
 * - Reuse one DatagramPacket and buffer in a receive loop, but reset its length (setLength) each time.
 * - receive() blocks for ever unless you call setSoTimeout (Q6).
 */
public final class Q5 {

    public static void main(String[] args) throws IOException {
        InetAddress loopback = InetAddress.getLoopbackAddress();
        try (DatagramSocket receiver = new DatagramSocket(new InetSocketAddress(loopback, 0));
             DatagramSocket sender = new DatagramSocket(new InetSocketAddress(loopback, 0))) {

            for (String text : new String[] {"one", "two", "three"}) {
                byte[] data = text.getBytes(StandardCharsets.UTF_8);
                sender.send(new DatagramPacket(data, data.length, loopback, receiver.getLocalPort()));
            }

            byte[] buffer = new byte[1500];
            DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
            for (int i = 0; i < 3; i++) {
                packet.setLength(buffer.length);                    // reset before each receive
                receiver.receive(packet);
                String text = new String(packet.getData(), 0, packet.getLength(), StandardCharsets.UTF_8);
                System.out.println("got '" + text + "' from port " + packet.getPort());
            }

            byte[] big = "0123456789".getBytes(StandardCharsets.UTF_8);
            sender.send(new DatagramPacket(big, big.length, loopback, receiver.getLocalPort()));
            DatagramPacket small = new DatagramPacket(new byte[4], 4);
            receiver.receive(small);
            System.out.println("truncated to " + small.getLength() + " bytes: "
                    + new String(small.getData(), 0, small.getLength(), StandardCharsets.UTF_8));
        }
    }
}
