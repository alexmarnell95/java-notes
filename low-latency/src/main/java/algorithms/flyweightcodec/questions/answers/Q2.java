package algorithms.flyweightcodec.questions.answers;

import algorithms.flyweightcodec.examples.OrderCodec;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;

/**
 * Q2: A message header and several message types.
 *
 * A stream of messages of different types needs a HEADER in front of each one:
 *   templateId   which message type this is (1 = NewOrder, 2 = Cancel) -> which flyweight to wrap
 *   blockLength  the size of the fixed block -> where the variable data starts, and how far to jump
 *   version      the schema version it was written with (Q4)
 *   varLength    bytes of variable-length data after the block (Q3)
 * Decoding a buffer is then a loop: wrap the header at the current offset, switch on templateId, wrap
 * the matching flyweight, handle it, then jump forward by the message length.
 *
 * Because every message says how long it is, a reader can SKIP types it doesn't understand: a gateway
 * that only cares about Cancels jumps straight over NewOrders without decoding them. This is the same
 * structure as SBE's messageHeader (libraries/sbe Q2), and similar to Aeron's frame header.
 *
 * Uses examples/OrderCodec, which has the header and both flyweights.
 *
 * Remember:
 * - Header = template id + block length + version (+ var data length): enough to dispatch and to skip.
 * - Decode loop: wrap header, switch on template id, wrap the flyweight, jump by the message length.
 * - Unknown message types can be skipped safely, because the length is in the header.
 */
public final class Q2 {

    public static void main(String[] args) {
        ByteBuffer buffer = ByteBuffer.allocateDirect(4_096).order(ByteOrder.LITTLE_ENDIAN);
        OrderCodec.Header header = new OrderCodec.Header();
        OrderCodec.NewOrder newOrder = new OrderCodec.NewOrder();
        OrderCodec.Cancel cancel = new OrderCodec.Cancel();

        int offset = 0;
        for (int i = 1; i <= 5; i++) {
            if (i % 3 == 0) {
                cancel.wrapForEncode(buffer, offset, header).orderId(i - 1);
            } else {
                newOrder.wrapForEncode(buffer, offset, header, 0).orderId(i).price(7_200 + i).quantity(100 * i).buy(i % 2 == 1);
            }
            offset += header.messageLength();
        }
        int end = offset;
        System.out.println("5 messages written in " + end + " bytes");

        int newOrders = 0;
        int cancels = 0;
        for (int at = 0; at < end; ) {
            header.wrap(buffer, at);
            switch (header.templateId()) {
                case OrderCodec.NewOrder.TEMPLATE_ID -> {
                    newOrder.wrapForDecode(buffer, at, header);
                    System.out.printf("  @%3d NewOrder  id %d %s %d @ %d%n", at, newOrder.orderId(),
                            newOrder.isBuy() ? "BUY " : "SELL", newOrder.quantity(), newOrder.price());
                    newOrders++;
                }
                case OrderCodec.Cancel.TEMPLATE_ID -> {
                    System.out.printf("  @%3d Cancel    id %d%n", at, cancel.wrapForDecode(buffer, at).orderId());
                    cancels++;
                }
                default -> System.out.println("  @" + at + " unknown template " + header.templateId() + ": skipped");
            }
            at += header.messageLength();
        }
        System.out.println(newOrders + " NewOrders, " + cancels + " Cancels");
        // 5 messages written in 208 bytes   (4 NewOrders x (8 + 40) + 1 Cancel x (8 + 8))
        //   @  0 NewOrder  id 1 BUY  100 @ 7201
        //   @ 48 NewOrder  id 2 SELL 200 @ 7202
        //   @ 96 Cancel    id 2
        //   @112 NewOrder  id 4 SELL 400 @ 7204
        //   @160 NewOrder  id 5 BUY  500 @ 7205
        // 4 NewOrders, 1 Cancels
    }
}
