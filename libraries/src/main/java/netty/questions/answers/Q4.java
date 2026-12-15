package netty.questions.answers;

import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.embedded.EmbeddedChannel;
import io.netty.handler.codec.LengthFieldBasedFrameDecoder;
import io.netty.handler.codec.LengthFieldPrepender;
import io.netty.handler.codec.MessageToByteEncoder;
import io.netty.handler.codec.MessageToMessageDecoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

/**
 * Q4: A custom binary codec, tested with EmbeddedChannel.
 *
 * Wire format of one frame:  [int length][long id][short symbolLength][symbol bytes][int quantity]
 * Pipeline, split into small pieces that each do one job:
 *   inbound:  LengthFieldBasedFrameDecoder (bytes -> one whole frame, length removed) -> TradeDecoder (frame -> Trade)
 *   outbound: TradeEncoder (Trade -> bytes) -> LengthFieldPrepender (adds the length)
 * Writes go through the pipeline from the END, so the encoder added LAST runs FIRST.
 *
 * EmbeddedChannel is a fake channel for unit tests (JUnit): writeInbound(bytes) pushes data through the
 * inbound handlers, and readInbound() takes out what came out the other end. writeOutbound/readOutbound
 * do the same for writes. No sockets, no threads, completely deterministic. Here it also proves that a
 * frame arriving in THREE pieces still decodes to ONE Trade.
 *
 * Remember:
 * - Reuse Netty's framing (LengthFieldBasedFrameDecoder + LengthFieldPrepender), and write only the
 *   message <-> bytes part yourself.
 * - MessageToByteEncoder for writes, ByteToMessageDecoder or MessageToMessageDecoder for reads.
 * - Test codecs with EmbeddedChannel: feed bytes in, check messages out, including split and joined frames.
 */
public final class Q4 {

    record Trade(long id, String symbol, int quantity) {
    }

    static final class TradeEncoder extends MessageToByteEncoder<Trade> {
        @Override
        protected void encode(ChannelHandlerContext ctx, Trade trade, ByteBuf out) {
            byte[] symbol = trade.symbol().getBytes(StandardCharsets.US_ASCII);
            out.writeLong(trade.id());
            out.writeShort(symbol.length);
            out.writeBytes(symbol);
            out.writeInt(trade.quantity());
        }
    }

    static final class TradeDecoder extends MessageToMessageDecoder<ByteBuf> {
        @Override
        protected void decode(ChannelHandlerContext ctx, ByteBuf frame, List<Object> out) {
            long id = frame.readLong();
            int symbolLength = frame.readShort();
            String symbol = frame.readCharSequence(symbolLength, StandardCharsets.US_ASCII).toString();
            int quantity = frame.readInt();
            out.add(new Trade(id, symbol, quantity));
        }                                                     // the frame is released for us afterwards
    }

    static EmbeddedChannel newChannel() {
        return new EmbeddedChannel(
                new LengthFieldBasedFrameDecoder(1_024, 0, 4, 0, 4),   // max 1 KB, 4-byte length at offset 0, strip it
                new TradeDecoder(),
                new LengthFieldPrepender(4),
                new TradeEncoder());
    }

    public static void main(String[] args) {
        EmbeddedChannel sender = newChannel();
        sender.writeOutbound(new Trade(1, "VOD.L", 500), new Trade(2, "AZN.L", 10));
        ByteBuf lengthPart = sender.readOutbound();          // LengthFieldPrepender writes the length separately...
        ByteBuf bodyPart = sender.readOutbound();             // ...from the body, to avoid a copy
        System.out.println("first trade on the wire: length field " + lengthPart.getInt(0) + ", body " + bodyPart.readableBytes() + " bytes");

        EmbeddedChannel receiver = newChannel();
        receiver.writeInbound(lengthPart, bodyPart);
        System.out.println("decoded: " + receiver.readInbound());

        ByteBuf second = io.netty.buffer.Unpooled.buffer();
        ByteBuf part;
        while ((part = sender.readOutbound()) != null) {
            second.writeBytes(part);
            part.release();
        }
        receiver.writeInbound(second.readRetainedSlice(3));                // arrives in three pieces
        System.out.println("after piece 1: " + receiver.readInbound());
        receiver.writeInbound(second.readRetainedSlice(10));
        System.out.println("after piece 2: " + receiver.readInbound());
        receiver.writeInbound(second.readRetainedSlice(second.readableBytes()));
        System.out.println("after piece 3: " + receiver.readInbound());
        second.release();
        sender.finishAndReleaseAll();
        receiver.finishAndReleaseAll();
        // first trade on the wire: length field 19, body 19 bytes
        // decoded: Trade[id=1, symbol=VOD.L, quantity=500]
        // after piece 1: null
        // after piece 2: null
        // after piece 3: Trade[id=2, symbol=AZN.L, quantity=10]
    }
}
