package features.networking.questions.answers;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Q10: Putting it together: a key-value server.
 *
 * The line-based protocol is the framing (Q4: one command per line). One virtual thread per client keeps
 * the code simple and blocking (Q3). The ConcurrentHashMap makes the shared store safe. Every bad input
 * gets an ERROR reply instead of killing the connection.
 *
 * Remember:
 * - Define the protocol precisely: commands, replies and error format. Text protocols are easy to test
 *   by hand (e.g. with `nc localhost <port>`).
 * - Treat every client input as untrusted: validate the command, the number of arguments and sizes.
 * - Shared server state needs thread-safe structures. Per-connection state can live in the handler's
 *   local variables.
 */
public final class Q10 {

    private static final Map<String, String> STORE = new ConcurrentHashMap<>();

    static String execute(String line) {
        String[] parts = line.trim().split("\\s+", 3);
        return switch (parts[0].toUpperCase()) {
            case "SET" -> {
                if (parts.length != 3) {
                    yield "ERROR usage: SET key value";
                }
                STORE.put(parts[1], parts[2]);
                yield "OK";
            }
            case "GET" -> parts.length == 2 ? STORE.getOrDefault(parts[1], "NOT_FOUND") : "ERROR usage: GET key";
            case "DEL" -> parts.length == 2 ? (STORE.remove(parts[1]) != null ? "OK" : "NOT_FOUND") : "ERROR usage: DEL key";
            default -> "ERROR unknown command " + parts[0];
        };
    }

    static void serve(Socket client) {
        try (client;
             BufferedReader in = new BufferedReader(new InputStreamReader(client.getInputStream(), StandardCharsets.UTF_8));
             PrintWriter out = new PrintWriter(client.getOutputStream(), true, StandardCharsets.UTF_8)) {
            String line;
            while ((line = in.readLine()) != null && !line.equalsIgnoreCase("QUIT")) {
                out.println(line.isBlank() ? "ERROR empty command" : execute(line));
            }
        } catch (IOException e) {
            System.out.println("client error: " + e.getMessage());
        }
    }

    static void runClient(String name, int port, List<String> commands) throws IOException {
        try (Socket s = new Socket(InetAddress.getLoopbackAddress(), port);
             BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream(), StandardCharsets.UTF_8));
             PrintWriter out = new PrintWriter(s.getOutputStream(), true, StandardCharsets.UTF_8)) {
            for (String command : commands) {
                out.println(command);
                System.out.println(name + ": " + command + " -> " + in.readLine());
            }
            out.println("QUIT");
        }
    }

    public static void main(String[] args) throws Exception {
        try (ServerSocket server = new ServerSocket(0, 50, InetAddress.getLoopbackAddress());
             ExecutorService handlers = Executors.newVirtualThreadPerTaskExecutor()) {
            Thread.ofPlatform().daemon().start(() -> {
                try {
                    while (true) {
                        Socket client = server.accept();
                        handlers.submit(() -> serve(client));
                    }
                } catch (IOException e) {
                    // server closed
                }
            });

            int port = server.getLocalPort();
            runClient("alice", port, List.of("SET colour blue", "GET colour"));
            try (ExecutorService clients = Executors.newVirtualThreadPerTaskExecutor()) {
                clients.submit(() -> {
                    runClient("bob", port, List.of("GET colour", "SET size large", "DEL colour", "GET colour"));
                    return null;
                });
                clients.submit(() -> {
                    runClient("carol", port, List.of("FLY away", "GET", "SET only-key"));
                    return null;
                });
            }
        }
    }
}
