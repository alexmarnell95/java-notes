package features.networking.questions.answers;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.MulticastSocket;
import java.net.NetworkInterface;
import java.net.SocketTimeoutException;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.CountDownLatch;

/**
 * Q7: Multicast.
 *
 * A sender sends ONE datagram to a GROUP address, and the network delivers a copy to every socket that
 * has JOINED that group. Each receiver binds the same port and calls joinGroup. The sender doesn't need
 * to join, or even know who's listening.
 *
 * 224.0.0.0 - 239.255.255.255 (224.0.0.0/4) is reserved for multicast groups. 239.x.x.x is for private
 * use inside an organisation, like 10.x.x.x for normal addresses.
 * TTL (time to live) limits how many router hops a packet may cross. TTL 0 = this host only, 1 = the
 * local network only (the default).
 *
 * Remember:
 * - Receivers: new MulticastSocket(port), then joinGroup(new InetSocketAddress(group, 0), networkInterface).
 * - Choose the network interface explicitly. Machines often have several, and the default may not
 *   carry multicast.
 * - Multicast is UDP: still unreliable and unordered. Real systems add sequence numbers to detect gaps.
 * - Many cloud networks don't support multicast at all. It's mostly used in data centres and on LANs.
 */
public final class Q7 {

    static final String GROUP = "239.1.2.3";

    static NetworkInterface pickInterface() throws IOException {
        NetworkInterface loopback = NetworkInterface.getByInetAddress(InetAddress.getLoopbackAddress());
        if (loopback != null && loopback.supportsMulticast()) {
            return loopback;
        }
        return NetworkInterface.networkInterfaces()
                .filter(ni -> {
                    try {
                        return ni.isUp() && ni.supportsMulticast();
                    } catch (IOException e) {
                        return false;
                    }
                })
                .findFirst().orElseThrow(() -> new IOException("no multicast-capable network interface"));
    }

    public static void main(String[] args) throws Exception {
        InetAddress group = InetAddress.getByName(GROUP);
        NetworkInterface nic = pickInterface();
        int port;
        try (DatagramSocket probe = new DatagramSocket(0)) {
            port = probe.getLocalPort();                          // find a free port to use for the group
        }
        CountDownLatch joined = new CountDownLatch(2);
        CountDownLatch finished = new CountDownLatch(2);

        for (String name : new String[] {"receiver-A", "receiver-B"}) {
            Thread.ofPlatform().daemon().start(() -> {
                try (MulticastSocket socket = new MulticastSocket(port)) {
                    socket.joinGroup(new InetSocketAddress(group, 0), nic);
                    socket.setSoTimeout(2_000);
                    joined.countDown();
                    for (int i = 0; i < 3; i++) {
                        DatagramPacket p = new DatagramPacket(new byte[256], 256);
                        socket.receive(p);
                        System.out.println(name + " got " + new String(p.getData(), 0, p.getLength(), StandardCharsets.UTF_8));
                    }
                    socket.leaveGroup(new InetSocketAddress(group, 0), nic);
                } catch (SocketTimeoutException e) {
                    System.out.println(name + " timed out: multicast may be blocked on interface " + nic.getName());
                } catch (IOException e) {
                    System.out.println(name + " error: " + e.getMessage());
                } finally {
                    finished.countDown();
                }
            });
        }

        joined.await();
        try (MulticastSocket sender = new MulticastSocket()) {
            sender.setNetworkInterface(nic);
            sender.setTimeToLive(0);                              // don't leave this machine
            for (String price : new String[] {"AAPL 190.10", "AAPL 190.12", "AAPL 190.09"}) {
                byte[] data = price.getBytes(StandardCharsets.UTF_8);
                sender.send(new DatagramPacket(data, data.length, group, port));
                Thread.sleep(20);
            }
        }
        finished.await();
    }
}
