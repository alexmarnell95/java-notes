package features.offheap.examples;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;

/**
 * Off-heap fixed-size records in a direct buffer, read and written at computed offsets.
 */
public final class DirectBufferExample {

    static final int PRICE = 0;           // long
    static final int QUANTITY = 8;        // int
    static final int RECORD_SIZE = 16;    // 12 bytes rounded up to keep longs 8-byte aligned

    public static void main(String[] args) {
        ByteBuffer records = ByteBuffer.allocateDirect(100 * RECORD_SIZE).order(ByteOrder.nativeOrder());
        int base = 5 * RECORD_SIZE;                     // record number 5
        records.putLong(base + PRICE, 7_215);
        records.putInt(base + QUANTITY, 300);
        System.out.println(records.getLong(base + PRICE) + " x " + records.getInt(base + QUANTITY));   // 7215 x 300
    }
}
