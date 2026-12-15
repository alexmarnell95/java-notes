package netty.questions.answers;

import io.netty.bootstrap.Bootstrap;
import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.Channel;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.MultiThreadIoEventLoopGroup;
import io.netty.channel.SimpleChannelInboundHandler;
import io.netty.channel.nio.NioIoHandler;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import io.netty.channel.socket.nio.NioSocketChannel;
import io.netty.handler.codec.LineBasedFrameDecoder;
import io.netty.handler.codec.string.StringDecoder;
import io.netty.handler.codec.string.StringEncoder;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

/**
 * Q1: What Netty is: an echo server and client.
 *
 * Netty is an asynchronous, event-driven networking framework built on Java NIO. A handful of threads
 * serve thousands of connections, with no thread per connection. Many other projects use it under the
 * hood: gRPC-Java, Cassandra, Elasticsearch, Spring WebFlux (Reactor Netty), Vert.x...
 *
 * - CHANNEL: one connection (or a listening socket).
 * - EVENT LOOP: a thread that owns many channels. It waits for I/O on all of them (a selector), and
 *   runs their handlers. Each channel stays on ONE event loop for its whole life, so its handlers are
 *   never called by two threads at once.
 * - EventLoopGroup: a pool of event loops. A server usually has a "boss" group (accepts connections)
 *   and a "worker" group (handles them).
 * - PIPELINE: each channel's chain of HANDLERS. Inbound data flows from the start (bytes) through
 *   decoders to your business handler (messages). Outbound writes flow back through encoders to bytes.
 *
 * vs plain sockets (networking): no thread per connection, no hand-written buffering and framing,
 * reusable codecs (HTTP, WebSocket, TLS...), and well-tested handling of the awkward cases.
 *
 * Remember:
 * - ServerBootstrap (server) / Bootstrap (client) + an EventLoopGroup + a ChannelInitializer that
 *   builds each new channel's pipeline.
 * - Decoders first, then your handler. Encoders handle writes. writeAndFlush() sends.
 * - Shut the groups down at the end (shutdownGracefully).
 */
public final class Q1 {

    public static void main(String[] args) throws InterruptedException {
        EventLoopGroup boss = new MultiThreadIoEventLoopGroup(1, NioIoHandler.newFactory());
        EventLoopGroup workers = new MultiThreadIoEventLoopGroup(NioIoHandler.newFactory());
        try {
            Channel server = new ServerBootstrap()
                    .group(boss, workers)
                    .channel(NioServerSocketChannel.class)
                    .childHandler(new ChannelInitializer<SocketChannel>() {
                        @Override
                        protected void initChannel(SocketChannel ch) {
                            ch.pipeline().addLast(
                                    new LineBasedFrameDecoder(1_024),                  // bytes -> one line per message
                                    new StringDecoder(StandardCharsets.UTF_8),         // line -> String
                                    new StringEncoder(StandardCharsets.UTF_8),         // String -> bytes (for writes)
                                    new SimpleChannelInboundHandler<String>() {        // business logic
                                        @Override
                                        protected void channelRead0(ChannelHandlerContext ctx, String line) {
                                            ctx.writeAndFlush(line.toUpperCase() + "\n");
                                        }
                                    });
                        }
                    })
                    .bind(0).sync().channel();                                         // port 0 = any free port
            int port = ((InetSocketAddress) server.localAddress()).getPort();
            System.out.println("server listening on port " + port);

            BlockingQueue<String> replies = new LinkedBlockingQueue<>();
            Channel client = new Bootstrap()
                    .group(workers)
                    .channel(NioSocketChannel.class)
                    .handler(new ChannelInitializer<SocketChannel>() {
                        @Override
                        protected void initChannel(SocketChannel ch) {
                            ch.pipeline().addLast(
                                    new LineBasedFrameDecoder(1_024),
                                    new StringDecoder(StandardCharsets.UTF_8),
                                    new StringEncoder(StandardCharsets.UTF_8),
                                    new SimpleChannelInboundHandler<String>() {
                                        @Override
                                        protected void channelRead0(ChannelHandlerContext ctx, String reply) {
                                            replies.add(reply);
                                        }
                                    });
                        }
                    })
                    .connect("localhost", port).sync().channel();

            for (String line : new String[] {"hello", "netty", "echo"}) {
                client.writeAndFlush(line + "\n");
                System.out.println("sent " + line + ", got back " + replies.poll(5, TimeUnit.SECONDS));
            }
            client.close().sync();
            server.close().sync();
        } finally {
            boss.shutdownGracefully(0, 1, TimeUnit.SECONDS);
            workers.shutdownGracefully(0, 1, TimeUnit.SECONDS);
        }
        // server listening on port ...
        // sent hello, got back HELLO / sent netty, got back NETTY / sent echo, got back ECHO
    }
}
