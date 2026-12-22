package features.networking.examples;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

/**
 * UDP: send and receive individual datagrams. No connection, no delivery guarantee.
 *
 * One send = one receive: datagrams are never joined or split. But if the receiver's buffer is too small, the
 * rest is thrown away (on every platform, with no exception in Java).
 *
 * The biggest possible payload is 65,507 bytes (IPv4), but keep it under about 1,400 so it fits in one network
 * packet. Bigger datagrams are split up, and losing any piece loses the whole thing.
 */
public final class UdpExample {

    static void send(DatagramSocket from, DatagramSocket to, String text) throws IOException {
        byte[] data = text.getBytes(StandardCharsets.UTF_8);
        from.send(new DatagramPacket(data, data.length, to.getLocalAddress(), to.getLocalPort()));
    }

    static DatagramPacket receive(DatagramSocket socket, int bufferSize) throws IOException {
        DatagramPacket packet = new DatagramPacket(new byte[bufferSize], bufferSize);
        socket.receive(packet);                                            // waits for one datagram
        return packet;
    }

    static String text(DatagramPacket packet) {                            // use getLength(): the buffer is usually bigger
        return new String(packet.getData(), 0, packet.getLength(), StandardCharsets.UTF_8);
    }

    public static void main(String[] args) throws Exception {
        InetAddress loopback = InetAddress.getLoopbackAddress();
        try (DatagramSocket receiver = new DatagramSocket(new InetSocketAddress(loopback, 0));
             DatagramSocket sender = new DatagramSocket(new InetSocketAddress(loopback, 0))) {
            receiver.setSoTimeout(1_000);                                  // don't wait for ever

            send(sender, receiver, "hello udp");
            DatagramPacket packet = receive(receiver, 1_500);
            System.out.println(text(packet));                              // hello udp
            System.out.println(packet.getPort() == sender.getLocalPort()); // true: the packet says who sent it

            send(sender, receiver, "a longer message");
            System.out.println(text(receive(receiver, 8)));                // a longer: the rest is lost
        }
    }
}
