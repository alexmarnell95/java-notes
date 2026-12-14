package features.networking.questions.answers;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

/**
 * Q2: A TCP echo server and client.
 *
 * Server: ServerSocket.accept() BLOCKS until a client connects, then returns a Socket for that client.
 * Each side reads the other's output through getInputStream and writes through getOutputStream.
 *
 * Remember:
 * - Wrap the socket streams: BufferedReader(InputStreamReader(in, UTF_8)) for reading lines, and
 *   PrintWriter(out, autoFlush=true) for writing them. Without a flush, the data sits in the buffer
 *   and the other side waits for ever.
 * - readLine() returns null when the other side closes the connection.
 * - Close sockets with try-with-resources. Closing the Socket closes its streams too.
 * - new ServerSocket(0, backlog, loopback) = any free port, local connections only.
 *   getLocalPort() tells you which port was chosen.
 */
public final class Q2 {

    public static void main(String[] args) throws IOException, InterruptedException {
        try (ServerSocket server = new ServerSocket(0, 50, InetAddress.getLoopbackAddress())) {
            int port = server.getLocalPort();

            Thread serverThread = Thread.ofPlatform().name("server").start(() -> {
                try (Socket client = server.accept();
                     BufferedReader in = new BufferedReader(new InputStreamReader(client.getInputStream(), StandardCharsets.UTF_8));
                     PrintWriter out = new PrintWriter(client.getOutputStream(), true, StandardCharsets.UTF_8)) {
                    String line;
                    while ((line = in.readLine()) != null) {
                        out.println(line.toUpperCase());
                    }
                } catch (IOException e) {
                    System.out.println("server error: " + e.getMessage());
                }
            });

            try (Socket socket = new Socket(InetAddress.getLoopbackAddress(), port);
                 BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
                 PrintWriter out = new PrintWriter(socket.getOutputStream(), true, StandardCharsets.UTF_8)) {
                for (String message : new String[] {"hello", "tcp", "world"}) {
                    out.println(message);
                    System.out.println("sent " + message + ", got " + in.readLine());
                }
            } // closing the client makes the server's readLine() return null
            serverThread.join();
        }
    }
}
