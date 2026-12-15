package netty.questions.answers;

import io.netty.bootstrap.ServerBootstrap;
import io.netty.buffer.Unpooled;
import io.netty.channel.Channel;
import io.netty.channel.ChannelFutureListener;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.MultiThreadIoEventLoopGroup;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.channel.nio.NioIoHandler;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import io.netty.handler.codec.http.DefaultFullHttpResponse;
import io.netty.handler.codec.http.FullHttpRequest;
import io.netty.handler.codec.http.FullHttpResponse;
import io.netty.handler.codec.http.HttpHeaderNames;
import io.netty.handler.codec.http.HttpMethod;
import io.netty.handler.codec.http.HttpObjectAggregator;
import io.netty.handler.codec.http.HttpResponseStatus;
import io.netty.handler.codec.http.HttpServerCodec;
import io.netty.handler.codec.http.HttpUtil;
import io.netty.handler.codec.http.HttpVersion;
import io.netty.handler.codec.http.QueryStringDecoder;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * Q6: Putting it together: a small HTTP server.
 *
 * Pipeline:
 *   HttpServerCodec          bytes <-> HTTP objects (request line and headers, then body chunks)
 *   HttpObjectAggregator     joins the pieces into ONE FullHttpRequest (up to a maximum size)
 *   HelloHandler             your code: look at the method and path, build a FullHttpResponse
 * Keep-alive: HTTP/1.1 connections are reused for many requests, so the handler only closes the
 * connection when the client didn't ask for keep-alive.
 *
 * This is what frameworks such as Spring WebFlux, Micronaut and Vert.x do underneath, with routing,
 * JSON binding and much more on top. Writing it by hand once shows what they're doing for you.
 *
 * Remember:
 * - HttpServerCodec + HttpObjectAggregator + a SimpleChannelInboundHandler<FullHttpRequest>.
 * - Set Content-Type and Content-Length, and honour keep-alive.
 * - Anything slow in the handler (a database call...) goes off the event loop (Q5).
 */
public final class Q6 {

    static final class HelloHandler extends SimpleChannelInboundHandler<FullHttpRequest> {
        @Override
        protected void channelRead0(ChannelHandlerContext ctx, FullHttpRequest request) {
            QueryStringDecoder uri = new QueryStringDecoder(request.uri());
            FullHttpResponse response;
            if (request.method().equals(HttpMethod.GET) && uri.path().equals("/hello")) {
                String name = uri.parameters().getOrDefault("name", List.of("world")).get(0);
                String json = "{\"greeting\":\"Hello, " + name.replace("\"", "") + "!\"}";
                response = respond(HttpResponseStatus.OK, json, "application/json");
            } else {
                response = respond(HttpResponseStatus.NOT_FOUND, "not found: " + uri.path(), "text/plain");
            }
            boolean keepAlive = HttpUtil.isKeepAlive(request);
            HttpUtil.setKeepAlive(response, keepAlive);
            var future = ctx.writeAndFlush(response);
            if (!keepAlive) {
                future.addListener(ChannelFutureListener.CLOSE);
            }
        }

        static FullHttpResponse respond(HttpResponseStatus status, String body, String contentType) {
            FullHttpResponse response = new DefaultFullHttpResponse(HttpVersion.HTTP_1_1, status,
                    Unpooled.copiedBuffer(body, StandardCharsets.UTF_8));
            response.headers()
                    .set(HttpHeaderNames.CONTENT_TYPE, contentType + "; charset=UTF-8")
                    .setInt(HttpHeaderNames.CONTENT_LENGTH, response.content().readableBytes());
            return response;
        }
    }

    public static void main(String[] args) throws InterruptedException, IOException {
        EventLoopGroup boss = new MultiThreadIoEventLoopGroup(1, NioIoHandler.newFactory());
        EventLoopGroup workers = new MultiThreadIoEventLoopGroup(NioIoHandler.newFactory());
        try {
            Channel server = new ServerBootstrap().group(boss, workers).channel(NioServerSocketChannel.class)
                    .childHandler(new ChannelInitializer<SocketChannel>() {
                        @Override
                        protected void initChannel(SocketChannel ch) {
                            ch.pipeline().addLast(new HttpServerCodec(), new HttpObjectAggregator(64 * 1024), new HelloHandler());
                        }
                    }).bind(0).sync().channel();
            int port = ((InetSocketAddress) server.localAddress()).getPort();

            try (HttpClient client = HttpClient.newHttpClient()) {
                for (String path : new String[] {"/hello?name=Alex", "/hello", "/missing"}) {
                    HttpResponse<String> response = client.send(
                            HttpRequest.newBuilder(URI.create("http://localhost:" + port + path)).build(),
                            HttpResponse.BodyHandlers.ofString());
                    System.out.printf("GET %-17s -> %d %s  (%s)%n", path, response.statusCode(), response.body(),
                            response.headers().firstValue("content-type").orElse(""));
                }
            }
            server.close().sync();
        } finally {
            boss.shutdownGracefully(0, 1, TimeUnit.SECONDS);
            workers.shutdownGracefully(0, 1, TimeUnit.SECONDS);
        }
        // GET /hello?name=Alex  -> 200 {"greeting":"Hello, Alex!"}  (application/json; charset=UTF-8)
        // GET /hello            -> 200 {"greeting":"Hello, world!"}  (application/json; charset=UTF-8)
        // GET /missing          -> 404 not found: /missing  (text/plain; charset=UTF-8)
    }
}
