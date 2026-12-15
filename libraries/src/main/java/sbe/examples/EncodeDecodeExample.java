package sbe.examples;

import org.agrona.concurrent.UnsafeBuffer;
import sbe.generated.MessageHeaderDecoder;
import sbe.generated.MessageHeaderEncoder;
import sbe.generated.NewOrderDecoder;
import sbe.generated.NewOrderEncoder;
import sbe.generated.Side;
import support.JvmFlags;

/**
 * Encode a message with the generated encoder, decode it with the generated decoder.
 * The classes come from resources/sbe/orders.xml (see the generateSbe task in build.gradle.kts).
 */
public final class EncodeDecodeExample {

    public static void main(String[] args) {
        if (JvmFlags.relaunchWith(JvmFlags.AGRONA, EncodeDecodeExample.class, args)) {
            return;
        }
        UnsafeBuffer buffer = new UnsafeBuffer(new byte[64]);

        new NewOrderEncoder()
                .wrapAndApplyHeader(buffer, 0, new MessageHeaderEncoder())
                .orderId(1).symbol("VOD.L").side(Side.BUY).quantity(100).price(7_215).account(9);

        NewOrderDecoder order = new NewOrderDecoder().wrapAndApplyHeader(buffer, 0, new MessageHeaderDecoder());
        System.out.println(order.orderId() + " " + order.side() + " " + order.quantity() + " " + order.symbol());   // 1 BUY 100 VOD.L
    }
}
