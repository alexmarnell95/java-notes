package sbe.questions.answers;

import org.agrona.concurrent.UnsafeBuffer;
import sbe.generated.CancelOrderDecoder;
import sbe.generated.CancelOrderEncoder;
import sbe.generated.MessageHeaderDecoder;
import sbe.generated.MessageHeaderEncoder;
import sbe.generated.NewOrderDecoder;
import sbe.generated.NewOrderEncoder;
import sbe.generated.Side;
import support.JvmFlags;

/**
 * Q2: The message header: several message types in one stream.
 *
 * Every message starts with the 8-byte MESSAGE HEADER from the schema:
 *   blockLength  the size of the message's fixed fields (its "root block"), in THIS message's version
 *   templateId   WHICH message it is (NewOrder = 1, CancelOrder = 2...). This is what you switch on.
 *   schemaId     which schema it belongs to (100), to reject messages from a different protocol
 *   version      which version of the schema the SENDER used (Q4)
 *
 * Reading a stream: wrap the header decoder at the current offset, check the schema id, switch on the
 * template id, and wrap that message's decoder AFTER the header, passing the header's blockLength and
 * version. Then move on by header length + the decoder's encodedLength().
 *
 * Remember:
 * - templateId tells you the message type, so switch on it to choose the decoder.
 * - Always wrap decoders with the header's blockLength and version (wrapAndApplyHeader does that).
 * - One set of reusable decoder objects handles the whole stream: no allocation per message.
 */
public final class Q2 {

    public static void main(String[] args) {
        if (JvmFlags.relaunchWith(JvmFlags.AGRONA, Q2.class, args)) {
            return;
        }
        UnsafeBuffer buffer = new UnsafeBuffer(new byte[256]);
        MessageHeaderEncoder headerEncoder = new MessageHeaderEncoder();
        NewOrderEncoder newOrder = new NewOrderEncoder();
        CancelOrderEncoder cancel = new CancelOrderEncoder();

        int offset = 0;
        newOrder.wrapAndApplyHeader(buffer, offset, headerEncoder).orderId(1).symbol("VOD.L").side(Side.BUY).quantity(100).price(7_215).account(7);
        offset += MessageHeaderEncoder.ENCODED_LENGTH + newOrder.encodedLength();
        cancel.wrapAndApplyHeader(buffer, offset, headerEncoder).orderId(1);
        offset += MessageHeaderEncoder.ENCODED_LENGTH + cancel.encodedLength();
        newOrder.wrapAndApplyHeader(buffer, offset, headerEncoder).orderId(2).symbol("BARC.L").side(Side.SELL).quantity(300).price(15_540).account(7);
        offset += MessageHeaderEncoder.ENCODED_LENGTH + newOrder.encodedLength();
        int end = offset;

        MessageHeaderDecoder header = new MessageHeaderDecoder();
        NewOrderDecoder newOrderDecoder = new NewOrderDecoder();
        CancelOrderDecoder cancelDecoder = new CancelOrderDecoder();

        offset = 0;
        while (offset < end) {
            header.wrap(buffer, offset);
            if (header.schemaId() != NewOrderDecoder.SCHEMA_ID) {
                throw new IllegalStateException("unknown schema " + header.schemaId());
            }
            int bodyOffset = offset + MessageHeaderDecoder.ENCODED_LENGTH;
            System.out.printf("at %2d: templateId=%d blockLength=%d version=%d -> ", offset, header.templateId(), header.blockLength(), header.version());
            int bodyLength = switch (header.templateId()) {
                case NewOrderDecoder.TEMPLATE_ID -> {
                    newOrderDecoder.wrap(buffer, bodyOffset, header.blockLength(), header.version());
                    System.out.println("NewOrder " + newOrderDecoder.orderId() + " " + newOrderDecoder.side() + " " + newOrderDecoder.symbol());
                    yield newOrderDecoder.encodedLength();
                }
                case CancelOrderDecoder.TEMPLATE_ID -> {
                    cancelDecoder.wrap(buffer, bodyOffset, header.blockLength(), header.version());
                    System.out.println("CancelOrder " + cancelDecoder.orderId());
                    yield cancelDecoder.encodedLength();
                }
                default -> throw new IllegalStateException("unknown template " + header.templateId());
            };
            offset = bodyOffset + bodyLength;
        }
        // at  0: templateId=1 blockLength=37 version=1 -> NewOrder 1 BUY VOD.L
        // at 45: templateId=2 blockLength=8 version=1 -> CancelOrder 1
        // at 61: templateId=1 blockLength=37 version=1 -> NewOrder 2 SELL BARC.L
    }
}
