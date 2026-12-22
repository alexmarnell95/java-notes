package features.networking.examples;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.io.UncheckedIOException;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Serving many clients at once: one loop accepts connections, and hands each to its own virtual thread. The loop
 * goes straight back to accept(), so a slow client only holds up itself. A single-threaded server would serve
 * them one after another.
 *
 * This one speaks a tiny text protocol: one command per line, one reply per line. Keeping "work out the
 * reply" (a plain method, String in and String out) apart from the socket code makes it easy to test.
 */
public final class MultiClientServerExample {

    static final Map<String, Integer> COUNTERS = new ConcurrentHashMap<>();   // shared by every client's thread

    /** "ADD name number" or "TOTAL name". A bad command gets an error reply; it never breaks the connection. */
    static String reply(String line) {
        String[] parts = line.trim().split("\\s+", 3);                       // at most 3 parts: the last keeps its spaces
        try {
            return switch (parts[0].toUpperCase(Locale.ROOT)) {
                case "ADD" -> parts.length == 3
                        ? "" + COUNTERS.merge(parts[1], Integer.parseInt(parts[2]), Integer::sum)
                        : "ERROR usage: ADD name number";
                case "TOTAL" -> parts.length == 2 ? "" + COUNTERS.getOrDefault(parts[1], 0) : "ERROR usage: TOTAL name";
                default -> "ERROR what is " + parts[0] + "?";
            };
        } catch (NumberFormatException _) {
            return "ERROR not a number: " + parts[2];
        }
    }

    static void serve(Socket client) {
        try (client;                                                          // closes the socket passed in
             BufferedReader in = new BufferedReader(new InputStreamReader(client.getInputStream(), StandardCharsets.UTF_8));
             PrintWriter out = new PrintWriter(client.getOutputStream(), true, StandardCharsets.UTF_8)) {
            String line;
            while ((line = in.readLine()) != null && !line.equals("BYE")) {
                Thread.sleep(50);                                             // pretend the work is slow
                out.println(reply(line));
            }
        } catch (IOException e) {
            System.out.println("client failed: " + e);                        // only this client is affected
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    static String ask(int port, String command) {
        try (Socket socket = new Socket(InetAddress.getLoopbackAddress(), port);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true, StandardCharsets.UTF_8)) {
            out.println(command);
            String answer = in.readLine();
            out.println("BYE");
            return answer;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public static void main(String[] args) throws Exception {
        try (ServerSocket server = new ServerSocket(0, 50, InetAddress.getLoopbackAddress());
             ExecutorService handlers = Executors.newVirtualThreadPerTaskExecutor()) {
            Thread.ofPlatform().daemon().start(() -> {
                while (true) {
                    try {
                        Socket client = server.accept();
                        handlers.submit(() -> serve(client));                 // hand it over, and go back to accept()
                    } catch (IOException e) {
                        return;                                               // the server socket was closed: stop
                    }
                }
            });

            int port = server.getLocalPort();
            long start = System.nanoTime();
            try (ExecutorService clients = Executors.newVirtualThreadPerTaskExecutor()) {
                for (int i = 0; i < 10; i++) {
                    clients.submit(() -> ask(port, "ADD visits 1"));
                }
            }                                                                 // waits for all 10
            long ms = (System.nanoTime() - start) / 1_000_000;
            System.out.println("10 clients at once: " + (ms < 450));          // 10 clients at once: true (one by one: 500 ms)
            System.out.println(ask(port, "TOTAL visits"));                    // 10
            System.out.println(ask(port, "ADD visits lots"));                 // ERROR not a number: lots
            System.out.println(ask(port, "JUMP"));                            // ERROR what is JUMP?
        }
    }
}
