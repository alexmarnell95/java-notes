package features.networking.examples;

import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.SelectionKey;
import java.nio.channels.Selector;
import java.nio.channels.ServerSocketChannel;
import java.nio.channels.SocketChannel;
import java.nio.charset.StandardCharsets;

/**
 * NIO selector: ONE thread serves many non-blocking connections by asking "which channels are ready?".
 * This is how Netty and most high-performance servers work underneath.
 */
public final class NioSelectorExample {

    public static void main(String[] args) throws Exception {
        Selector selector = Selector.open();
        ServerSocketChannel server = ServerSocketChannel.open();
        server.bind(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0));
        server.configureBlocking(false);
        server.register(selector, SelectionKey.OP_ACCEPT);                 // tell me when a client connects
        int port = ((InetSocketAddress) server.getLocalAddress()).getPort();

        Thread clientThread = Thread.ofPlatform().start(() -> {
            try (SocketChannel client = SocketChannel.open(new InetSocketAddress(InetAddress.getLoopbackAddress(), port))) {
                client.write(ByteBuffer.wrap("ping".getBytes(StandardCharsets.UTF_8)));
                ByteBuffer reply = ByteBuffer.allocate(64);
                client.read(reply);
                reply.flip();
                System.out.println("client got: " + StandardCharsets.UTF_8.decode(reply));
            } catch (IOException e) {
                e.printStackTrace();
            }
        });

        boolean done = false;
        while (!done) {
            selector.select();                                             // blocks until something is ready
            for (var it = selector.selectedKeys().iterator(); it.hasNext(); ) {
                SelectionKey key = it.next();
                it.remove();
                if (key.isAcceptable()) {
                    SocketChannel client = server.accept();
                    client.configureBlocking(false);
                    client.register(selector, SelectionKey.OP_READ);       // now tell me when it sends data
                } else if (key.isReadable()) {
                    SocketChannel client = (SocketChannel) key.channel();
                    ByteBuffer buf = ByteBuffer.allocate(64);
                    if (client.read(buf) > 0) {
                        buf.flip();
                        String msg = StandardCharsets.UTF_8.decode(buf).toString();
                        client.write(ByteBuffer.wrap(("pong for " + msg).getBytes(StandardCharsets.UTF_8)));
                    }
                    client.close();
                    done = true;
                }
            }
        }
        clientThread.join();
        server.close();
        selector.close();
    }
}
