package features.networking.examples;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Locale;

/**
 * java.net.http.HttpClient: build a request, send it, read the status and body.
 *   send(...)       waits for the response
 *   sendAsync(...)  returns a CompletableFuture straight away
 * An error status such as 404 is NOT an exception: check statusCode(). Exceptions mean no response at all.
 * Create one client and reuse it.
 *
 * (A tiny local server is started first, so the example works offline.)
 */
public final class HttpClientExample {

    static void answer(HttpExchange exchange, int status, String text) throws IOException {
        byte[] body = text.getBytes(StandardCharsets.UTF_8);
        exchange.sendResponseHeaders(status, body.length);                 // the length in bytes. Headers come first
        exchange.getResponseBody().write(body);
        exchange.close();
    }

    public static void main(String[] args) throws Exception {
        HttpServer server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
        server.createContext("/time", exchange -> answer(exchange, 200, "12:00"));
        server.createContext("/shout", exchange -> {
            if (!exchange.getRequestMethod().equals("POST")) {
                answer(exchange, 405, "POST only");                        // 405 = method not allowed
                return;
            }
            String sent = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            answer(exchange, 200, sent.toUpperCase(Locale.ROOT));
        });
        server.start();
        String base = "http://" + server.getAddress().getHostString() + ":" + server.getAddress().getPort();

        try (HttpClient client = HttpClient.newHttpClient()) {
            HttpRequest get = HttpRequest.newBuilder(URI.create(base + "/time"))
                    .timeout(Duration.ofSeconds(2))
                    .GET()
                    .build();
            HttpResponse<String> response = client.send(get, HttpResponse.BodyHandlers.ofString());
            System.out.println(response.statusCode() + " " + response.body());   // 200 12:00

            HttpRequest post = HttpRequest.newBuilder(URI.create(base + "/shout"))
                    .POST(HttpRequest.BodyPublishers.ofString("quiet"))
                    .build();
            String shouted = client.sendAsync(post, HttpResponse.BodyHandlers.ofString()) // doesn't wait...
                    .thenApply(r -> r.statusCode() + " " + r.body())
                    .join();                                                     // ...until here
            System.out.println(shouted);                                         // 200 QUIET

            HttpRequest wrong = HttpRequest.newBuilder(URI.create(base + "/shout")).build(); // GET is the default
            System.out.println(client.send(wrong, HttpResponse.BodyHandlers.ofString()).statusCode()); // 405
        } finally {
            server.stop(0);
        }
    }
}
