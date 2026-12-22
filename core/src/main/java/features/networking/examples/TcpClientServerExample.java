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
import java.util.List;

/**
 * TCP: a ServerSocket accepts a connection; both sides then read and write streams.
 *
 * - accept() waits for a client, and returns a new Socket for talking to it.
 * - readLine() returns null when the other side has closed its connection.
 * - Turn on autoflush in the PrintWriter (the `true`), or println stays in the buffer and both sides wait for ever.
 * - Name the encoding on both sides.
 */
public final class TcpClientServerExample {

    static void serveOne(ServerSocket server) {
        try (Socket client = server.accept();                              // waits for a connection
             BufferedReader in = new BufferedReader(new InputStreamReader(client.getInputStream(), StandardCharsets.UTF_8));
             PrintWriter out = new PrintWriter(client.getOutputStream(), true, StandardCharsets.UTF_8)) {
            String line;
            while ((line = in.readLine()) != null) {                       // until the client disconnects
                out.println(line.length() + " letters");
            }
            System.out.println("server: client left");
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public static void main(String[] args) throws Exception {
        try (ServerSocket server = new ServerSocket(0, 50, InetAddress.getLoopbackAddress())) { // port 0 = any free port
            Thread serverThread = Thread.ofPlatform().start(() -> serveOne(server)); // its own thread: accept() blocks

            try (Socket socket = new Socket(InetAddress.getLoopbackAddress(), server.getLocalPort());
                 BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
                 PrintWriter out = new PrintWriter(socket.getOutputStream(), true, StandardCharsets.UTF_8)) {
                for (String word : List.of("cat", "horse")) {
                    out.println(word);
                    System.out.println(word + ": " + in.readLine());       // cat: 3 letters
                }
            }                                                              // closing the socket ends the server's loop
            serverThread.join();
        }
    }
}
