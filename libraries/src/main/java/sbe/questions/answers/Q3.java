package sbe.questions.answers;

import org.agrona.concurrent.UnsafeBuffer;
import sbe.generated.BookSnapshotDecoder;
import sbe.generated.BookSnapshotEncoder;
import sbe.generated.MessageHeaderDecoder;
import sbe.generated.MessageHeaderEncoder;
import support.JvmFlags;

/**
 * Q3: Repeating groups and variable-length data.
 *
 * A message's layout, in this order:
 *   1. the ROOT BLOCK: fixed fields at fixed offsets (symbol)
 *   2. REPEATING GROUPS, one after another: a small header (entry size + count), then the entries,
 *      each a fixed block (bids, then asks)
 *   3. VARIABLE-LENGTH DATA: a length, then the bytes (note)
 *
 * Only the root block has fixed offsets. Where the asks start depends on how many bids there were, and
 * where the note starts depends on both. So the encoder and decoder track a moving position (limit),
 * and you MUST write and read in SCHEMA ORDER: root fields, then each group in turn (declaring its count
 * FIRST), then the var data. Skipping a group, or reading the note before the asks, reads the wrong
 * bytes. (SBE can generate checks for this: the system property sbe.enable.access.order.checks.)
 *
 * Remember:
 * - Order: fixed fields -> groups (count first, then next() for each entry) -> variable-length data.
 * - Decode in exactly the order you encode. Even for groups you don't need, iterate over them to skip.
 * - Prefer fixed-size fields. Groups and var data are flexible, but slower to navigate.
 */
public final class Q3 {

    public static void main(String[] args) {
        if (JvmFlags.relaunchWith(JvmFlags.AGRONA, Q3.class, args)) {
            return;
        }
        UnsafeBuffer buffer = new UnsafeBuffer(new byte[512]);

        BookSnapshotEncoder encoder = new BookSnapshotEncoder();
        encoder.wrapAndApplyHeader(buffer, 0, new MessageHeaderEncoder()).symbol("VOD.L");
        encoder.bidsCount(2)                                       // count first
                .next().price(7_214).quantity(500)
                .next().price(7_213).quantity(1_200);
        encoder.asksCount(3)
                .next().price(7_216).quantity(300)
                .next().price(7_217).quantity(800)
                .next().price(7_218).quantity(2_000);
        encoder.note("pre-open auction");                           // var data last
        System.out.println("encoded length: " + (MessageHeaderEncoder.ENCODED_LENGTH + encoder.encodedLength()) + " bytes");

        BookSnapshotDecoder decoder = new BookSnapshotDecoder();
        decoder.wrapAndApplyHeader(buffer, 0, new MessageHeaderDecoder());
        System.out.println("symbol " + decoder.symbol());
        for (BookSnapshotDecoder.BidsDecoder bid : decoder.bids()) {          // same order as encoded
            System.out.println("  bid " + bid.quantity() + " @ " + bid.price());
        }
        BookSnapshotDecoder.AsksDecoder asks = decoder.asks();
        System.out.println("  " + asks.count() + " asks:");
        for (BookSnapshotDecoder.AsksDecoder ask : asks) {
            System.out.println("  ask " + ask.quantity() + " @ " + ask.price());
        }
        System.out.println("note: " + decoder.note());
        // encoded length: 104 bytes (8 header + 8 symbol + 4 + 2x12 bids + 4 + 3x12 asks + 4 + 16 note)
        // symbol VOD.L
        //   bid 500 @ 7214 / bid 1200 @ 7213
        //   3 asks: ask 300 @ 7216 / ask 800 @ 7217 / ask 2000 @ 7218
        // note: pre-open auction
    }
}
