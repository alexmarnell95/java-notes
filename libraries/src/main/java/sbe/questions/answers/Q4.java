package sbe.questions.answers;

import org.agrona.concurrent.UnsafeBuffer;
import sbe.generated.MessageHeaderDecoder;
import sbe.generated.MessageHeaderEncoder;
import sbe.generated.NewOrderDecoder;
import sbe.generated.NewOrderEncoder;
import sbe.generated.Side;
import support.JvmFlags;

/**
 * Q4: Schema evolution: adding a field safely.
 *
 * Schema version 1 added <field name="account" ... sinceVersion="1"/> at the END of NewOrder's root
 * block. Version-0 messages are 8 bytes shorter (blockLength 29 instead of 37).
 *
 * NEW decoder, OLD message: the header says version 0, so the decoder knows the message has no
 * account field, and account() returns the field's NULL VALUE (for an optional int64, Long.MIN_VALUE)
 * instead of reading bytes that belong to something else.
 * OLD decoder, NEW message: the old decoder knows nothing about account. It reads the fields it knows,
 * and uses the header's blockLength (37, not its own 29) to find where the message ends, so the extra
 * field is simply SKIPPED. That's why decoders must always be wrapped with the header's blockLength.
 *
 * Safe changes: ADD fields at the end of a block (with sinceVersion, and the version bumped), add new
 * groups or var data at the end, add new message types, add enum values (old code must handle unknowns).
 * Breaking changes: remove, reorder or resize fields, or change a type. Those need a new schema id or a
 * coordinated upgrade of every sender and receiver.
 *
 * Remember:
 * - Only ADD, only at the END, with sinceVersion. Never remove, reorder or retype.
 * - New decoders get the null value for missing fields. Check for it (accountNullValue()).
 * - Old decoders skip unknown fields using the header's blockLength.
 */
public final class Q4 {

    static final int VERSION_0_BLOCK_LENGTH = NewOrderEncoder.BLOCK_LENGTH - 8;    // without account

    public static void main(String[] args) {
        if (JvmFlags.relaunchWith(JvmFlags.AGRONA, Q4.class, args)) {
            return;
        }
        UnsafeBuffer buffer = new UnsafeBuffer(new byte[128]);

        // Simulate a message from an OLD (version 0) sender: no account field.
        MessageHeaderEncoder header = new MessageHeaderEncoder();
        NewOrderEncoder encoder = new NewOrderEncoder();
        encoder.wrapAndApplyHeader(buffer, 0, header).orderId(7).symbol("AZN.L").side(Side.SELL).quantity(10).price(1_042_000);
        header.wrap(buffer, 0).version(0).blockLength(VERSION_0_BLOCK_LENGTH);    // what a v0 encoder would have written

        MessageHeaderDecoder headerDecoder = new MessageHeaderDecoder();
        NewOrderDecoder decoder = new NewOrderDecoder();
        decoder.wrapAndApplyHeader(buffer, 0, headerDecoder);
        long account = decoder.account();
        System.out.println("message version " + decoder.actingVersion() + ", block length " + headerDecoder.blockLength()
                + ", current schema version " + NewOrderDecoder.SCHEMA_VERSION);
        System.out.println("order " + decoder.orderId() + " " + decoder.symbol() + ", account = "
                + (account == NewOrderDecoder.accountNullValue() ? "(not set: null value " + account + ")" : account));
        System.out.println("account was added in version " + NewOrderDecoder.accountSinceVersion());
        // message version 0, block length 29, current schema version 1   (this decoder's own block length is 37)
        // order 7 AZN.L, account = (not set: null value -9223372036854775808)
        // account was added in version 1
    }
}
