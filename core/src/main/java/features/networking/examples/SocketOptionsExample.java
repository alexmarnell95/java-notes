package features.networking.examples;

import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketTimeoutException;

/**
 * Timeouts: without them, a dead server can block a thread for ever.
 *   connect(address, ms)   how long to wait for the connection. Create an unconnected Socket() first
 *   setSoTimeout(ms)       how long each READ may wait. The socket still works afterwards
 *
 * Options:
 *   TCP_NODELAY    turns off Nagle's algorithm, which holds small writes back to combine them into fewer packets.
 *                  That saves bandwidth but adds delay, so low-latency systems turn it off
 *   SO_KEEPALIVE   sends a probe now and then on an idle connection, to notice if the other side has vanished.
 *                  The default is about 2 hours, so many systems send their own heartbeats instead
 *   SO_REUSEADDR   lets a server restart on a port whose old connections are still closing (TIME_WAIT)
 */
public final class SocketOptionsExample {

    public static void main(String[] args) throws IOException {
        InetAddress loopback = InetAddress.getLoopbackAddress();
        try (ServerSocket silent = new ServerSocket()) {                   // not bound yet, so options can be set first
            silent.setReuseAddress(true);
            silent.bind(new InetSocketAddress(loopback, 0));               // never replies to anyone

            try (Socket socket = new Socket()) {
                socket.setTcpNoDelay(true);
                socket.setKeepAlive(true);
                socket.connect(new InetSocketAddress(loopback, silent.getLocalPort()), 500); // at most 500 ms
                System.out.println(socket.getTcpNoDelay() + " " + socket.getKeepAlive());    // true true

                socket.setSoTimeout(100);
                long start = System.nanoTime();
                try {
                    socket.getInputStream().read();
                } catch (SocketTimeoutException e) {
                    long ms = (System.nanoTime() - start) / 1_000_000;
                    System.out.println("read gave up after about 100 ms: " + (ms >= 90 && ms < 1_000)); // read gave up after about 100 ms: true
                }
            }
        }

        // An address nobody answers at. (192.0.2.x is reserved for examples like this one.)
        try (Socket socket = new Socket()) {
            socket.connect(new InetSocketAddress("192.0.2.1", 80), 200);
            System.out.println("connected?!");
        } catch (IOException e) {                                          // SocketTimeoutException, or "no route" offline
            System.out.println("couldn't connect: " + e.getClass().getSimpleName());
        }
    }
}
