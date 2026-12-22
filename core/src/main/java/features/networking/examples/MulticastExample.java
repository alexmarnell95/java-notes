package features.networking.examples;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.MulticastSocket;
import java.net.NetworkInterface;
import java.net.SocketTimeoutException;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Multicast: receivers join a group address; one send reaches every member.
 *
 * Addresses in 224.0.0.0/4 (224.x to 239.x) name a GROUP, not a machine. 239.x.x.x is for private use.
 * TTL (time to live): how many routers a packet may cross. 0 = this machine only, 1 = the local network.
 * Many networks, VPNs and cloud providers block multicast, so always use a timeout.
 */
public final class MulticastExample {

    /** The loopback interface if it can do multicast, otherwise the first working one that can. */
    static NetworkInterface chooseInterface() throws IOException {
        NetworkInterface loopback = NetworkInterface.getByInetAddress(InetAddress.getLoopbackAddress());
        if (loopback != null && loopback.supportsMulticast()) {
            return loopback;
        }
        return NetworkInterface.networkInterfaces().filter(MulticastExample::usable).findFirst()
                .orElseThrow(() -> new IOException("no multicast interface"));
    }

    private static boolean usable(NetworkInterface nic) {
        try {
            return nic.isUp() && nic.supportsMulticast();
        } catch (IOException e) {
            return false;
        }
    }

    public static void main(String[] args) throws Exception {
        InetAddress group = InetAddress.getByName("239.1.2.4");
        NetworkInterface nic = chooseInterface();
        try (MulticastSocket first = new MulticastSocket(0);
             MulticastSocket second = new MulticastSocket(first.getLocalPort()); // several can share a multicast port
             MulticastSocket sender = new MulticastSocket()) {
            for (MulticastSocket receiver : List.of(first, second)) {
                receiver.joinGroup(new InetSocketAddress(group, 0), nic);        // join BEFORE anything is sent
                receiver.setSoTimeout(2_000);
            }

            sender.setNetworkInterface(nic);
            sender.setTimeToLive(0);                                             // stay on this machine
            byte[] data = "tick".getBytes(StandardCharsets.UTF_8);
            sender.send(new DatagramPacket(data, data.length, group, first.getLocalPort())); // ONE send, to the group

            for (MulticastSocket receiver : List.of(first, second)) {
                DatagramPacket packet = new DatagramPacket(new byte[256], 256);
                try {
                    receiver.receive(packet);
                    System.out.println("received: " + new String(packet.getData(), 0, packet.getLength(), StandardCharsets.UTF_8)); // received: tick
                } catch (SocketTimeoutException e) {
                    System.out.println("nothing arrived: multicast may be blocked here");
                }
                receiver.leaveGroup(new InetSocketAddress(group, 0), nic);
            }
        }
    }
}
