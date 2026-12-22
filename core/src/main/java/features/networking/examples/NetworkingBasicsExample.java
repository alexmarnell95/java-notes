package features.networking.examples;

import java.io.IOException;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;

/**
 * IP address: identifies a machine (strictly, a network interface). Port: a number from 0 to 65535 that
 * identifies a program on it. Socket: one end of a conversation, at an IP address + port.
 *
 *                     TCP                    UDP                     Multicast (UDP to a group)
 *   Connection        yes                    no                      no: receivers join a group
 *   Delivery, order   guaranteed             neither                 neither
 *   Boundaries        no: a stream of bytes  yes: whole datagrams    yes
 *   Receivers         one                    one                     everyone in the group
 *   Used for          web, databases, email  DNS, games, voice       market data, discovery
 *
 * Trading systems send ORDERS over TCP, because none may be lost, and prices over MULTICAST: one send reaches
 * everybody at the same moment, and a lost price is soon replaced by a newer one.
 */
public final class NetworkingBasicsExample {

    public static void main(String[] args) throws IOException {
        InetAddress local = InetAddress.getByName("127.0.0.1");
        System.out.println(local.isLoopbackAddress());                      // true: "this machine", never leaves it
        System.out.println(InetAddress.getByName("239.1.1.1").isMulticastAddress()); // true: 224.0.0.0 to 239.255.255.255

        try (ServerSocket server = new ServerSocket(0, 50, local)) {        // port 0 = "give me any free port"
            int port = server.getLocalPort();
            try (Socket client = new Socket(local, port); Socket accepted = server.accept()) {
                System.out.println(client.getPort() == port);               // true: the server's port
                System.out.println(client.getLocalPort() == accepted.getPort()); // true: the client got its own port
            }
        }
    }
}
