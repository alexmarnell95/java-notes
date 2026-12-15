package features.cpucaches.questions.answers;

import org.openjdk.jol.info.ClassLayout;
import org.openjdk.jol.info.GraphLayout;

/**
 * Q5: Object layout: headers, references and boxing.
 *
 * Every object starts with a HEADER: a mark word (8 bytes: hash code, lock state, GC age) and a class
 * pointer (4 bytes with compressed class pointers, on by default). So an object is at least 12 bytes
 * plus its fields, rounded UP to a multiple of 8. An Integer is 12 + 4 = 16 bytes, to hold 4 bytes of
 * data. Arrays add a 4-byte length.
 *
 * COMPRESSED REFERENCES (compressed oops): on heaps under 32 GB, references are 4 bytes instead of 8.
 * One reason not to set -Xmx to just over 32 GB: every reference doubles in size.
 *
 * FIELD ORDER: the JVM does NOT keep fields in source order. It packs them to avoid wasted padding
 * (big fields first, and small ones filling gaps). You can't control layout with field order, which
 * matters for false sharing (see falsesharing).
 *
 * The result for cache use: an Integer[] of a million values is the array (4 MB of references) PLUS a
 * million separate 16-byte objects. An int[] is 4 MB with the values themselves in it: a quarter of the
 * memory, and no pointer chasing.
 *
 * (JOL is OpenJDK's Java Object Layout tool. It may print a warning about attaching an agent; that's
 * harmless here.)
 *
 * Remember:
 * - Object header: 12 bytes (with compressed class pointers). Objects are rounded up to 8 bytes.
 * - Integer = 16 bytes for 4 bytes of data. Boxing multiplies memory, and adds a pointer per value.
 * - The JVM reorders fields. Use JOL's ClassLayout.parseClass(...).toPrintable() to see the real layout.
 */
public final class Q5 {

    static final class Order {
        byte side;
        long price;
        int quantity;
        boolean active;
        String symbol;
    }

    public static void main(String[] args) {
        System.out.println(ClassLayout.parseClass(Integer.class).toPrintable());
        System.out.println(ClassLayout.parseClass(Order.class).toPrintable());

        int n = 1_000_000;
        int[] primitives = new int[n];
        Integer[] boxed = new Integer[n];
        for (int i = 0; i < n; i++) {
            primitives[i] = i;
            boxed[i] = i;                         // autoboxing: a new Integer for each value above 127
        }
        System.out.printf("int[%,d]:     %,12d bytes%n", n, GraphLayout.parseInstance((Object) primitives).totalSize());
        System.out.printf("Integer[%,d]: %,12d bytes (the array plus %,d Integer objects)%n", n,
                GraphLayout.parseInstance((Object) boxed).totalSize(), GraphLayout.parseInstance((Object) boxed).totalCount() - 1);
        // java.lang.Integer: 8-byte mark + 4-byte class pointer + int value at offset 12 = 16 bytes
        // Order: quantity (int) at 12 fills the gap after the header, then price (long) at 16, side and active
        //        at 24-25, 2 bytes of padding, symbol (a 4-byte compressed reference) at 28 = 32 bytes.
        //        NOT the source order (side, price, quantity, active, symbol).
        // int[1,000,000]:        4,000,016 bytes
        // Integer[1,000,000]:   20,000,016 bytes (the array plus 1,000,000 Integer objects: 5 times the memory)
    }
}
