package features.networking.examples;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

/**
 * TCP: a ServerSocket accepts a connection; both sides then read and write streams.
 */
public final class TcpClientServerExample {

    public static void main(String[] args) throws Exception {
        try (ServerSocket server = new ServerSocket(0, 50, InetAddress.getLoopbackAddress())) { // port 0 = any free port
            Thread serverThread = Thread.ofPlatform().start(() -> {
                try (Socket client = server.accept();                          // waits for a connection
                     BufferedReader in = new BufferedReader(new InputStreamReader(client.getInputStream(), StandardCharsets.UTF_8));
                     PrintWriter out = new PrintWriter(client.getOutputStream(), true, StandardCharsets.UTF_8)) {
                    out.println("echo: " + in.readLine());
                } catch (Exception e) {
                    e.printStackTrace();
                }
            });

            try (Socket socket = new Socket(InetAddress.getLoopbackAddress(), server.getLocalPort());
                 BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
                 PrintWriter out = new PrintWriter(socket.getOutputStream(), true, StandardCharsets.UTF_8)) { // autoFlush
                out.println("hello");
                System.out.println(in.readLine());                               // echo: hello
            }
            serverThread.join();
        }
    }
}
