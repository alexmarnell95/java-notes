package sbe.examples;

import org.agrona.concurrent.UnsafeBuffer;
import sbe.generated.BookSnapshotDecoder;
import sbe.generated.BookSnapshotEncoder;
import sbe.generated.MessageHeaderDecoder;
import sbe.generated.MessageHeaderEncoder;
import support.JvmFlags;

/**
 * A repeating group: write the count first, then each entry; read them back in the same order.
 */
public final class GroupsExample {

    public static void main(String[] args) {
        if (JvmFlags.relaunchWith(JvmFlags.AGRONA, GroupsExample.class, args)) {
            return;
        }
        UnsafeBuffer buffer = new UnsafeBuffer(new byte[256]);

        BookSnapshotEncoder encoder = new BookSnapshotEncoder().wrapAndApplyHeader(buffer, 0, new MessageHeaderEncoder());
        encoder.symbol("BARC.L");
        encoder.bidsCount(2).next().price(15_530).quantity(100).next().price(15_520).quantity(400);
        encoder.asksCount(0);                     // every group must be written, even if empty
        encoder.note("");                         // and the var data, after the groups

        BookSnapshotDecoder decoder = new BookSnapshotDecoder().wrapAndApplyHeader(buffer, 0, new MessageHeaderDecoder());
        System.out.println(decoder.symbol());
        for (BookSnapshotDecoder.BidsDecoder bid : decoder.bids()) {
            System.out.println("  " + bid.quantity() + " @ " + bid.price());
        }
        // BARC.L / 100 @ 15530 / 400 @ 15520
    }
}
