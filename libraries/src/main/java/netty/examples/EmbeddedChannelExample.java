package netty.examples;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.embedded.EmbeddedChannel;
import io.netty.handler.codec.LineBasedFrameDecoder;
import io.netty.handler.codec.string.StringDecoder;
import java.nio.charset.StandardCharsets;

/**
 * Test handlers without a network: push bytes in, read messages out.
 */
public final class EmbeddedChannelExample {

    public static void main(String[] args) {
        EmbeddedChannel channel = new EmbeddedChannel(new LineBasedFrameDecoder(100), new StringDecoder(StandardCharsets.UTF_8));

        ByteBuf bytes = Unpooled.copiedBuffer("first\nsec", StandardCharsets.UTF_8);
        channel.writeInbound(bytes);
        channel.writeInbound(Unpooled.copiedBuffer("ond\n", StandardCharsets.UTF_8));

        String message;
        while ((message = channel.readInbound()) != null) {
            System.out.println(message);                          // first / second
        }
        channel.finishAndReleaseAll();
    }
}
