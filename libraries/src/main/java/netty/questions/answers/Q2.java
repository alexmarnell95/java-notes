package netty.questions.answers;

import io.netty.bootstrap.Bootstrap;
import io.netty.bootstrap.ServerBootstrap;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.Channel;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.MultiThreadIoEventLoopGroup;
import io.netty.channel.nio.NioIoHandler;
import io.netty.channel.socket.SocketChannel;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import io.netty.channel.socket.nio.NioSocketChannel;
import io.netty.handler.codec.LineBasedFrameDecoder;
import io.netty.util.ReferenceCountUtil;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Q2: TCP is a stream: framing messages.
 *
 * TCP delivers a STREAM OF BYTES, not messages. The boundaries between your writes are NOT kept:
 * - many small writes can arrive in ONE read (here, 100 messages in 1 or a few reads)
 * - one large write can arrive in MANY reads (a 200 KB message, in several pieces)
 * So "one channelRead = one message" is wrong. It may even seem to work on localhost, with small
 * messages, and then fail in production.
 *
 * FRAMING puts the boundaries back. A frame decoder at the start of the pipeline buffers the bytes and
 * passes on exactly one complete message at a time:
 *   LineBasedFrameDecoder           messages end with \n (or \r\n)
 *   DelimiterBasedFrameDecoder      any delimiter
 *   FixedLengthFrameDecoder         every message is N bytes
 *   LengthFieldBasedFrameDecoder    each message starts with its length (the usual choice for binary
 *                                   protocols, Q4). LengthFieldPrepender adds the length when writing.
 *
 * Remember:
 * - TCP has no message boundaries. Always put a frame decoder first in the pipeline.
 * - Length-prefixed framing for binary protocols, delimiters for text.
 * - Frame decoders have a MAXIMUM frame size, which protects the server from huge or malicious messages.
 */
public final class Q2 {

    /** Counts channelRead calls and bytes. Raw ByteBufs must be released (Q3). */
    @ChannelHandler.Sharable
    static final class Counter extends ChannelInboundHandlerAdapter {
        final AtomicInteger reads = new AtomicInteger();
        final AtomicInteger bytes = new AtomicInteger();

        @Override
        public void channelRead(ChannelHandlerContext ctx, Object msg) {
            reads.incrementAndGet();
            bytes.addAndGet(((ByteBuf) msg).readableBytes());
            ReferenceCountUtil.release(msg);
        }
    }

    static int[] countReads(EventLoopGroup group, boolean framed, ByteBuf data, int expectedBytes) throws InterruptedException {
        Counter counter = new Counter();
        Channel server = new ServerBootstrap().group(group).channel(NioServerSocketChannel.class)
                .childHandler(new ChannelInitializer<SocketChannel>() {
                    @Override
                    protected void initChannel(SocketChannel ch) {
                        if (framed) {
                            ch.pipeline().addLast(new LineBasedFrameDecoder(300_000));
                        }
                        ch.pipeline().addLast(counter);
                    }
                })
                .bind(0).sync().channel();
        int port = ((InetSocketAddress) server.localAddress()).getPort();
        Channel client = new Bootstrap().group(group).channel(NioSocketChannel.class)
                .handler(new ChannelInboundHandlerAdapter())
                .connect("localhost", port).sync().channel();

        client.writeAndFlush(data).sync();
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(5);
        while (counter.bytes.get() < expectedBytes && System.nanoTime() < deadline) {
            Thread.sleep(10);
        }
        Thread.sleep(50);
        client.close().sync();
        server.close().sync();
        return new int[] {counter.reads.get(), counter.bytes.get()};
    }

    static ByteBuf hundredSmallMessages() {
        StringBuilder text = new StringBuilder();
        for (int i = 0; i < 100; i++) {
            text.append("msg-").append(i).append('\n');
        }
        return Unpooled.copiedBuffer(text, StandardCharsets.UTF_8);       // all 100 in one write
    }

    static ByteBuf oneBigMessage() {
        String body = "x".repeat(200_000) + "\n";
        return Unpooled.copiedBuffer(body, StandardCharsets.UTF_8);
    }

    public static void main(String[] args) throws InterruptedException {
        EventLoopGroup group = new MultiThreadIoEventLoopGroup(NioIoHandler.newFactory());
        try {
            int smallBytes = hundredSmallMessages().readableBytes();
            int[] raw = countReads(group, false, hundredSmallMessages(), smallBytes);
            System.out.printf("100 small messages, no framing:  %3d channelRead calls (%,d bytes)%n", raw[0], raw[1]);
            raw = countReads(group, false, oneBigMessage(), 200_001);
            System.out.printf("1 big message, no framing:       %3d channelRead calls (%,d bytes)%n", raw[0], raw[1]);

            int[] framed = countReads(group, true, hundredSmallMessages(), smallBytes - 100);
            System.out.printf("100 small messages, line framing: %3d messages%n", framed[0]);
            framed = countReads(group, true, oneBigMessage(), 200_000);
            System.out.printf("1 big message, line framing:      %3d message (%,d bytes)%n", framed[0], framed[1]);
        } finally {
            group.shutdownGracefully(0, 1, TimeUnit.SECONDS);
        }
        // 100 small messages, no framing:    1 channelRead calls (690 bytes)       (or a few: it varies)
        // 1 big message, no framing:         5 channelRead calls (200,001 bytes)  (it varies)
        // 100 small messages, line framing: 100 messages
        // 1 big message, line framing:        1 message (200,000 bytes: the \n is removed)
    }
}
