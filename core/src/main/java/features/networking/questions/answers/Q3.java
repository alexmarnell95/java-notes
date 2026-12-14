package features.networking.questions.answers;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Q3: Serving many clients.
 *
 * The accept loop only accepts. Each connection is handed to its own (virtual) thread, so a slow
 * client never holds up the others. With Q2's single-threaded server, client 2 would wait until client
 * 1 disconnected.
 *
 * Remember:
 * - Pattern: while (open) { Socket s = server.accept(); executor.submit(() -> handle(s)); }
 * - Virtual threads make "one thread per connection" scale to many thousands of connections with
 *   simple blocking code. (Before them, servers needed NIO selectors or a framework like Netty.)
 * - Closing the ServerSocket makes a blocked accept() throw SocketException. Use that to stop the loop.
 */
public final class Q3 {

    static void handle(Socket client) {
        try (client;
             BufferedReader in = new BufferedReader(new InputStreamReader(client.getInputStream(), StandardCharsets.UTF_8));
             PrintWriter out = new PrintWriter(client.getOutputStream(), true, StandardCharsets.UTF_8)) {
            String name = in.readLine();
            Thread.sleep(100); // simulate slow work: clients still overlap
            out.println("hello " + name + " from " + Thread.currentThread());
        } catch (IOException | InterruptedException e) {
            System.out.println("handler error: " + e.getMessage());
        }
    }

    public static void main(String[] args) throws Exception {
        ServerSocket server = new ServerSocket(0, 50, InetAddress.getLoopbackAddress());
        ExecutorService handlers = Executors.newVirtualThreadPerTaskExecutor();
        Thread acceptor = Thread.ofPlatform().start(() -> {
            try {
                while (!server.isClosed()) {
                    Socket client = server.accept();
                    handlers.submit(() -> handle(client));
                }
            } catch (IOException e) {
                // server closed: stop accepting
            }
        });

        long start = System.nanoTime();
        try (ExecutorService clients = Executors.newVirtualThreadPerTaskExecutor()) {
            for (int i = 1; i <= 5; i++) {
                String name = "client-" + i;
                clients.submit(() -> {
                    try (Socket s = new Socket(InetAddress.getLoopbackAddress(), server.getLocalPort());
                         BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream(), StandardCharsets.UTF_8));
                         PrintWriter out = new PrintWriter(s.getOutputStream(), true, StandardCharsets.UTF_8)) {
                        out.println(name);
                        System.out.println(in.readLine().replaceAll(" from .*", ""));
                    }
                    return null;
                });
            }
        }
        System.out.println("5 clients served in " + (System.nanoTime() - start) / 1_000_000 + " ms (about 100, not 500)");
        server.close();
        acceptor.join();
        handlers.close();
    }
}
