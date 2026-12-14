package features.networking.examples;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

/**
 * UDP: send and receive individual datagrams. No connection, no delivery guarantee.
 */
public final class UdpExample {

    public static void main(String[] args) throws Exception {
        InetAddress loopback = InetAddress.getLoopbackAddress();
        try (DatagramSocket receiver = new DatagramSocket(new InetSocketAddress(loopback, 0));
             DatagramSocket sender = new DatagramSocket()) {
            receiver.setSoTimeout(1_000);                                       // don't wait for ever

            byte[] data = "hello udp".getBytes(StandardCharsets.UTF_8);
            sender.send(new DatagramPacket(data, data.length, loopback, receiver.getLocalPort()));

            DatagramPacket packet = new DatagramPacket(new byte[1500], 1500);
            receiver.receive(packet);
            System.out.println(new String(packet.getData(), 0, packet.getLength(), StandardCharsets.UTF_8));
        }
    }
}
