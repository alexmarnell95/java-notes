package features.networking.questions.answers;

import java.io.IOException;
import java.io.InputStream;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketTimeoutException;

/**
 * Q8: Socket options and timeouts.
 *
 * - CONNECT timeout: socket.connect(address, ms). Without it, connecting to a host that silently drops
 *   packets can hang for a minute or more.
 * - READ timeout: socket.setSoTimeout(ms). Blocking reads then throw SocketTimeoutException instead of
 *   waiting for ever. The connection is still usable afterwards.
 * - TCP_NODELAY: turns OFF Nagle's algorithm. Nagle holds back small writes until earlier data is
 *   acknowledged, so they can be combined into fewer, bigger packets. That's good for throughput, but it
 *   adds DELAY to small messages (tens of ms, made worse by "delayed ACK" on the other side). Low-latency
 *   systems send small, urgent messages, so they always set TCP_NODELAY = true.
 * - SO_REUSEADDR: allows binding a port that's still in TIME_WAIT from a previous run, so a restarted
 *   server doesn't fail with "address already in use".
 * - SO_KEEPALIVE: the OS sends occasional probes on idle connections to detect dead peers. The default
 *   interval is hours, so applications often send their own heartbeats.
 *
 * Remember:
 * - Every network call needs a timeout: connect, read, and the overall request.
 * - TCP_NODELAY = true for request/response and latency-sensitive protocols.
 * - Socket options must be set BEFORE connect or bind to take effect.
 */
public final class Q8 {

    public static void main(String[] args) throws IOException {
        try (Socket socket = new Socket()) {
            long start = System.nanoTime();
            try {
                socket.connect(new InetSocketAddress("10.255.255.1", 81), 300); // a non-routable address: never answers
            } catch (SocketTimeoutException e) {
                System.out.println("connect timed out after ~" + (System.nanoTime() - start) / 1_000_000 + " ms");
            } catch (IOException e) {
                System.out.println("connect failed quickly: " + e.getMessage() + " (no route on this machine)");
            }
        }

        try (ServerSocket silent = new ServerSocket(0, 50, InetAddress.getLoopbackAddress())) {
            silent.setReuseAddress(true);
            try (Socket client = new Socket()) {
                client.setTcpNoDelay(true);
                client.setKeepAlive(true);
                client.connect(new InetSocketAddress(InetAddress.getLoopbackAddress(), silent.getLocalPort()), 1_000);
                client.setSoTimeout(200);
                System.out.println("TCP_NODELAY=" + client.getTcpNoDelay() + " SO_KEEPALIVE=" + client.getKeepAlive());
                try (Socket _ = silent.accept()) {                 // accepted, but the server never writes
                    InputStream in = client.getInputStream();
                    try {
                        in.read();
                    } catch (SocketTimeoutException e) {
                        System.out.println("read timed out after 200 ms; connected still: " + client.isConnected());
                    }
                }
            }
        }
    }
}
