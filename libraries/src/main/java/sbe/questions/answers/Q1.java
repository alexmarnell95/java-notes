package sbe.questions.answers;

import org.agrona.concurrent.UnsafeBuffer;
import sbe.generated.MessageHeaderDecoder;
import sbe.generated.MessageHeaderEncoder;
import sbe.generated.NewOrderDecoder;
import sbe.generated.NewOrderEncoder;
import sbe.generated.Side;
import support.JvmFlags;

/**
 * Q1: What SBE is: encoding and decoding a message.
 *
 * SBE (Simple Binary Encoding) is a FIX Trading Community standard for binary messages, designed for
 * low latency. It's used by exchanges (CME's market data and order entry) and trading systems, and
 * Aeron uses it for its own protocol. The Java implementation is by Real Logic (as for Agrona and Aeron).
 *
 * You describe the messages in an XML SCHEMA (resources/sbe/orders.xml): types, enums, and messages
 * made of fields at FIXED positions. The SbeTool generator produces an ENCODER and a DECODER class per
 * message. They're FLYWEIGHTS, exactly like Agrona Q2's hand-written ones: wrap a buffer, then
 * get/set fields in place. No objects are created per message, nothing is copied, and every field is
 * at a known offset, so reading one field doesn't require parsing the rest.
 *
 * Size: this order is 8 (header) + 37 (fields) = 45 bytes. The same data as JSON is about twice as
 * big, and needs parsing: digits to numbers, field names to compare.
 *
 * Remember:
 * - Schema (XML) -> generated encoder/decoder flyweights -> wrap a buffer and get/set fields.
 * - wrapAndApplyHeader writes or reads the 8-byte message header as well.
 * - Prices as fixed-point integers (here in hundredths). Strings as fixed-length char arrays where you can.
 * - The decoder's toString() prints the message, for debugging (it allocates, so not on the hot path).
 */
public final class Q1 {

    public static void main(String[] args) {
        if (JvmFlags.relaunchWith(JvmFlags.AGRONA, Q1.class, args)) {
            return;
        }
        UnsafeBuffer buffer = new UnsafeBuffer(new byte[128]);

        NewOrderEncoder encoder = new NewOrderEncoder();
        encoder.wrapAndApplyHeader(buffer, 0, new MessageHeaderEncoder())
                .orderId(1001)
                .symbol("VOD.L")
                .side(Side.BUY)
                .quantity(500)
                .price(7_215)                                   // 72.15
                .account(42);
        int length = MessageHeaderEncoder.ENCODED_LENGTH + encoder.encodedLength();

        NewOrderDecoder decoder = new NewOrderDecoder();
        decoder.wrapAndApplyHeader(buffer, 0, new MessageHeaderDecoder());
        System.out.printf("order %d: %s %d %s @ %d.%02d for account %d%n", decoder.orderId(), decoder.side(),
                decoder.quantity(), decoder.symbol(), decoder.price() / 100, decoder.price() % 100, decoder.account());
        System.out.println("encoded length: " + length + " bytes");

        String json = "{\"orderId\":1001,\"symbol\":\"VOD.L\",\"side\":\"BUY\",\"quantity\":500,\"price\":7215,\"account\":42}";
        System.out.println("as JSON: " + json.length() + " bytes");
        System.out.println(decoder);
        // order 1001: BUY 500 VOD.L @ 72.15 for account 42
        // encoded length: 45 bytes
        // as JSON: 87 bytes
        // [NewOrder](sbeTemplateId=1|sbeSchemaId=100|...):orderId=1001|symbol=VOD.L|side=BUY|quantity=500|price=7215|account=42
    }
}
