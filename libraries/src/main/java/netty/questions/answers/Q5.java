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
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

/**
 * Q5: Never block the event loop.
 *
 * One event loop thread serves MANY channels. If a handler blocks it (Thread.sleep, a JDBC query, a
 * blocking HTTP call, a big file read, a slow lock, or even heavy CPU work), EVERY other channel on that
 * loop waits too. Here the server has ONE worker thread. Client A asks for something slow, and client B's
 * quick request, on a different connection, has to wait for A's to finish.
 *
 * Fix: hand the blocking work to an ordinary ExecutorService, and send the reply from there:
 *   workers.execute(() -> { String result = slowWork(); ctx.writeAndFlush(result); });
 * ctx.writeAndFlush() is safe to call from ANY thread: Netty passes the write to the channel's event
 * loop. The event loop only reads, decodes and writes, so it stays free for every other channel.
 * (Older Netty versions also allowed pipeline.addLast(eventExecutorGroup, handler). Netty 4.2 deprecates
 * that, so offload the work yourself.)
 * Watch out: replies can now come back in a different ORDER from the requests on one connection. If
 * order matters, use one executor thread per connection, or add request ids.
 *
 * Remember:
 * - NEVER block an event loop thread. That includes sleeping, blocking I/O, waiting on futures, and long
 *   computations.
 * - Offload blocking work to an executor, then ctx.writeAndFlush() the result (safe from any thread).
 * - Netty's own futures: use addListener, never .sync() or .get() on an event loop thread (Netty
 *   throws BlockingOperationException if it notices).
 */
public final class Q5 {

    static String handle(String request) throws InterruptedException {
        if (request.equals("slow")) {
            Thread.sleep(500);                                           // blocking!
        }
        return request + " done\n";
    }

    /** Runs the work ON the event loop: blocks every channel on that loop. */
    static final class BlockingHandler extends SimpleChannelInboundHandler<String> {
        @Override
        protected void channelRead0(ChannelHandlerContext ctx, String request) throws InterruptedException {
            ctx.writeAndFlush(handle(request));
        }
    }

    /** Hands the work to an executor, and writes the reply from there. */
    static final class OffloadingHandler extends SimpleChannelInboundHandler<String> {
        private final ExecutorService executor;

        OffloadingHandler(ExecutorService executor) {
            this.executor = executor;
        }

        @Override
        protected void channelRead0(ChannelHandlerContext ctx, String request) {
            executor.execute(() -> {
                try {
                    ctx.writeAndFlush(handle(request));                  // safe from any thread
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });
        }
    }

    static long fastRequestMillis(ExecutorService executor) throws InterruptedException {
        EventLoopGroup boss = new MultiThreadIoEventLoopGroup(1, NioIoHandler.newFactory());
        EventLoopGroup oneWorker = new MultiThreadIoEventLoopGroup(1, NioIoHandler.newFactory());   // ONE event loop
        EventLoopGroup clients = new MultiThreadIoEventLoopGroup(2, NioIoHandler.newFactory());
        try {
            Channel server = new ServerBootstrap().group(boss, oneWorker).channel(NioServerSocketChannel.class)
                    .childHandler(new ChannelInitializer<SocketChannel>() {
                        @Override
                        protected void initChannel(SocketChannel ch) {
                            ch.pipeline().addLast(new LineBasedFrameDecoder(1_024), new StringDecoder(StandardCharsets.UTF_8),
                                    new StringEncoder(StandardCharsets.UTF_8),
                                    executor == null ? new BlockingHandler() : new OffloadingHandler(executor));
                        }
                    }).bind(0).sync().channel();
            int port = ((InetSocketAddress) server.localAddress()).getPort();

            BlockingQueue<String> repliesA = new LinkedBlockingQueue<>();
            BlockingQueue<String> repliesB = new LinkedBlockingQueue<>();
            Channel clientA = connect(clients, port, repliesA);
            Channel clientB = connect(clients, port, repliesB);

            clientA.writeAndFlush("slow\n");
            Thread.sleep(50);                                            // A's slow request is now running
            long start = System.nanoTime();
            clientB.writeAndFlush("fast\n");
            repliesB.poll(5, TimeUnit.SECONDS);
            long millis = (System.nanoTime() - start) / 1_000_000;
            repliesA.poll(5, TimeUnit.SECONDS);

            clientA.close().sync();
            clientB.close().sync();
            server.close().sync();
            return millis;
        } finally {
            boss.shutdownGracefully(0, 1, TimeUnit.SECONDS);
            oneWorker.shutdownGracefully(0, 1, TimeUnit.SECONDS);
            clients.shutdownGracefully(0, 1, TimeUnit.SECONDS);
        }
    }

    static Channel connect(EventLoopGroup group, int port, BlockingQueue<String> replies) throws InterruptedException {
        return new Bootstrap().group(group).channel(NioSocketChannel.class)
                .handler(new ChannelInitializer<SocketChannel>() {
                    @Override
                    protected void initChannel(SocketChannel ch) {
                        ch.pipeline().addLast(new LineBasedFrameDecoder(1_024), new StringDecoder(StandardCharsets.UTF_8),
                                new StringEncoder(StandardCharsets.UTF_8), new SimpleChannelInboundHandler<String>() {
                                    @Override
                                    protected void channelRead0(ChannelHandlerContext ctx, String reply) {
                                        replies.add(reply);
                                    }
                                });
                    }
                }).connect("localhost", port).sync().channel();
    }

    public static void main(String[] args) throws InterruptedException {
        System.out.println("blocking on the event loop:  B's fast request took " + fastRequestMillis(null) + " ms");
        try (ExecutorService executor = Executors.newFixedThreadPool(4)) {
            System.out.println("offloaded to an executor:    B's fast request took " + fastRequestMillis(executor) + " ms");
        }
        // blocking on the event loop:  B's fast request took ~450 ms   (waiting for A's 500 ms sleep)
        // offloaded to an executor:    B's fast request took ~1-10 ms
    }
}
