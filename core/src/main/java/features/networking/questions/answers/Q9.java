package features.networking.questions.answers;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executors;

/**
 * Q9: HTTP with HttpClient.
 *
 * java.net.http.HttpClient (Java 11+) is the JDK's modern HTTP client. It supports HTTP/1.1 and HTTP/2,
 * both sync (send) and async (sendAsync, which returns a CompletableFuture). It replaces HttpURLConnection.
 *
 * Remember:
 * - Build ONE HttpClient and reuse it. It holds a connection pool.
 * - Set a connectTimeout on the client and a timeout on each request.
 * - BodyHandlers.ofString() / ofByteArray() / ofInputStream() decide how the response body is read.
 * - HttpClient does NOT throw for 4xx/5xx statuses. Check response.statusCode() yourself.
 * - com.sun.net.httpserver is handy for tests and demos. Real services use a framework (Spring Boot,
 *   Javalin, Helidon...).
 */
public final class Q9 {

    static void respond(HttpExchange exchange, int status, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().add("Content-Type", "text/plain; charset=utf-8");
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream out = exchange.getResponseBody()) {
            out.write(bytes);
        }
    }

    public static void main(String[] args) throws Exception {
        HttpServer server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
        server.createContext("/hello", ex -> respond(ex, 200, "hello from the server"));
        server.createContext("/echo", ex -> {
            if (!ex.getRequestMethod().equals("POST")) {
                respond(ex, 405, "POST only");
                return;
            }
            respond(ex, 200, "you sent: " + new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8));
        });
        server.setExecutor(Executors.newVirtualThreadPerTaskExecutor());
        server.start();
        String base = "http://localhost:" + server.getAddress().getPort();

        try (HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(2)).build()) {
            HttpRequest get = HttpRequest.newBuilder(URI.create(base + "/hello")).timeout(Duration.ofSeconds(2)).GET().build();
            HttpResponse<String> response = client.send(get, HttpResponse.BodyHandlers.ofString());
            System.out.println("sync GET:   " + response.statusCode() + " " + response.body());

            HttpRequest post = HttpRequest.newBuilder(URI.create(base + "/echo"))
                    .POST(HttpRequest.BodyPublishers.ofString("some data")).build();
            CompletableFuture<HttpResponse<String>> future = client.sendAsync(post, HttpResponse.BodyHandlers.ofString());
            HttpResponse<String> asyncResponse = future.join();
            System.out.println("async POST: " + asyncResponse.statusCode() + " " + asyncResponse.body());

            HttpResponse<String> wrongMethod = client.send(
                    HttpRequest.newBuilder(URI.create(base + "/echo")).GET().build(), HttpResponse.BodyHandlers.ofString());
            System.out.println("GET /echo:  " + wrongMethod.statusCode() + " (no exception thrown)");
        } finally {
            server.stop(0);
        }
    }
}
