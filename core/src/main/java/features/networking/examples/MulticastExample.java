package features.networking.examples;

import java.net.DatagramPacket;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.MulticastSocket;
import java.net.NetworkInterface;
import java.nio.charset.StandardCharsets;

/**
 * Multicast: receivers join a group address; one send reaches every member.
 */
public final class MulticastExample {

    public static void main(String[] args) throws Exception {
        InetAddress group = InetAddress.getByName("239.1.2.4");           // 239.x.x.x = private multicast range
        NetworkInterface nic = NetworkInterface.getByInetAddress(InetAddress.getLoopbackAddress());
        int port = 45_678;

        try (MulticastSocket receiver = new MulticastSocket(port);
             MulticastSocket sender = new MulticastSocket()) {
            receiver.joinGroup(new InetSocketAddress(group, 0), nic);   // join the group
            receiver.setSoTimeout(2_000);
            sender.setNetworkInterface(nic);
            sender.setTimeToLive(0);                                       // stay on this machine

            byte[] data = "tick".getBytes(StandardCharsets.UTF_8);
            sender.send(new DatagramPacket(data, data.length, group, port)); // send to the GROUP

            DatagramPacket packet = new DatagramPacket(new byte[256], 256);
            receiver.receive(packet);
            System.out.println("received: " + new String(packet.getData(), 0, packet.getLength(), StandardCharsets.UTF_8));
            receiver.leaveGroup(new InetSocketAddress(group, 0), nic);
        }
    }
}
