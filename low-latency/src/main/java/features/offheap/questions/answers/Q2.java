package features.offheap.questions.answers;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;

/**
 * Q2: Structured data in a buffer: offsets and byte order.
 *
 * Off-heap there are no objects: a "record" is just a range of bytes, and each field is at a fixed
 * OFFSET within it. With a fixed RECORD SIZE, record i starts at i * RECORD_SIZE:
 *     offset  0: long id         (8 bytes)
 *     offset  8: long price      (8 bytes)
 *     offset 16: int  quantity   (4 bytes)
 *     offset 20: 4 bytes padding, so every record (and every long) starts on an 8-byte boundary
 *     RECORD_SIZE = 24
 * Use the ABSOLUTE methods, getLong(index) / putLong(index, value): they take a byte offset and don't
 * touch the buffer's position, so there's no flip()/position bookkeeping.
 *
 * BYTE ORDER: a ByteBuffer is BIG-ENDIAN by default (most significant byte first: "network order", what
 * Java's DataOutputStream uses). x86 and ARM CPUs are LITTLE-ENDIAN. Calling
 * buffer.order(ByteOrder.nativeOrder()) (or LITTLE_ENDIAN) avoids byte-swapping on every access, and
 * matches what C code, SBE (little-endian by default) and Agrona expect. Both sides of a protocol must
 * agree: the same bytes read in the other order give a completely different number.
 *
 * Remember:
 * - Fixed-size records: field offset + i * RECORD_SIZE. Keep longs 8-byte aligned.
 * - Use absolute get/put(index): no position/flip state.
 * - ByteBuffers default to BIG-endian. Set the order explicitly, usually nativeOrder() / LITTLE_ENDIAN.
 */
public final class Q2 {

    static final int ID = 0;
    static final int PRICE = 8;
    static final int QUANTITY = 16;
    static final int RECORD_SIZE = 24;

    public static void main(String[] args) {
        int count = 1_000;
        ByteBuffer records = ByteBuffer.allocateDirect(count * RECORD_SIZE).order(ByteOrder.LITTLE_ENDIAN);
        for (int i = 0; i < count; i++) {
            int base = i * RECORD_SIZE;
            records.putLong(base + ID, 1_000 + i);
            records.putLong(base + PRICE, 7_200 + i % 50);
            records.putInt(base + QUANTITY, 10 * (i % 9 + 1));
        }
        long notional = 0;
        for (int i = 0; i < count; i++) {
            int base = i * RECORD_SIZE;
            notional += records.getLong(base + PRICE) * records.getInt(base + QUANTITY);
        }
        int base = 42 * RECORD_SIZE;
        System.out.printf("record 42: id %d, price %d, quantity %d%n",
                records.getLong(base + ID), records.getLong(base + PRICE), records.getInt(base + QUANTITY));
        System.out.println("total notional: " + notional);

        ByteBuffer twoOrders = ByteBuffer.allocate(8);
        twoOrders.order(ByteOrder.BIG_ENDIAN).putInt(0, 1);
        System.out.printf("1 written big-endian:    bytes %02x %02x %02x %02x%n", twoOrders.get(0), twoOrders.get(1), twoOrders.get(2), twoOrders.get(3));
        System.out.println("  ...read as little-endian: " + twoOrders.order(ByteOrder.LITTLE_ENDIAN).getInt(0));
        System.out.println("this CPU's native order: " + ByteOrder.nativeOrder());
        // record 42: id 1042, price 7242, quantity 70
        // total notional: 360936640
        // 1 written big-endian:    bytes 00 00 00 01
        //   ...read as little-endian: 16777216
        // this CPU's native order: LITTLE_ENDIAN
    }
}
