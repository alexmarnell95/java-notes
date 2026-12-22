package features.networking.examples;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.SocketTimeoutException;
import java.nio.charset.StandardCharsets;

/**
 * Asking again over UDP. Nothing tells the sender that a datagram was lost, so the application has to: wait for
 * an answer with a time limit, and send again if none comes. TCP does all this for you. With UDP you choose what
 * to do: retry, skip it, or send something newer.
 *
 * Retrying means the server may get the same request twice, so requests should be safe to repeat, or carry an id
 * so that duplicates can be spotted.
 */
public final class UdpRetryExample {

    /** A server on a bad day: loses the first request, and answers the second. */
    static void forgetfulServer(DatagramSocket socket) {
        try {
            DatagramPacket packet = new DatagramPacket(new byte[100], 100);
            socket.receive(packet);                                        // ignored, as if it was lost
            socket.receive(packet);
            byte[] answer = "12:30".getBytes(StandardCharsets.UTF_8);
            socket.send(new DatagramPacket(answer, answer.length, packet.getSocketAddress())); // back to the sender
        } catch (IOException e) {
            System.out.println("server stopped: " + e);
        }
    }

    static String askTime(DatagramSocket socket, InetSocketAddress server, int attempts) throws IOException {
        byte[] question = "time?".getBytes(StandardCharsets.UTF_8);
        socket.setSoTimeout(100);                                          // receive() now gives up after 100 ms
        for (int attempt = 1; attempt <= attempts; attempt++) {
            socket.send(new DatagramPacket(question, question.length, server));
            try {
                DatagramPacket answer = new DatagramPacket(new byte[100], 100);
                socket.receive(answer);
                return new String(answer.getData(), 0, answer.getLength(), StandardCharsets.UTF_8);
            } catch (SocketTimeoutException e) {
                System.out.println("no answer to attempt " + attempt);     // no answer to attempt 1
            }
        }
        throw new IOException("no answer after " + attempts + " attempts");
    }

    public static void main(String[] args) throws IOException {
        InetAddress loopback = InetAddress.getLoopbackAddress();
        try (DatagramSocket server = new DatagramSocket(new InetSocketAddress(loopback, 0));
             DatagramSocket client = new DatagramSocket(new InetSocketAddress(loopback, 0))) {
            Thread.ofPlatform().daemon().start(() -> forgetfulServer(server));
            System.out.println(askTime(client, new InetSocketAddress(loopback, server.getLocalPort()), 4)); // 12:30
        }
    }
}
