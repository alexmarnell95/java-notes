package features.offheap.questions.answers;

import java.lang.management.GarbageCollectorMXBean;
import java.lang.management.ManagementFactory;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.List;
import support.Jvm;

/**
 * Q5: Putting it together: big data, no GC cost.
 *
 * Every live heap object must be traced by every full GC (and every old-generation marking cycle), and
 * every live object a GC moves must be copied. 5 million small Order objects means 5 million objects to
 * trace and copy. The same data in ONE direct buffer (Q2's layout) is a single small ByteBuffer object
 * as far as the GC is concerned: the 120 MB behind it is never looked at.
 *
 * The demo times System.gc() (a full, stop-the-world GC with G1) in child JVMs holding each layout. The
 * full GC is the extreme case, but young and mixed collections, card scanning and marking all scale with
 * the number of live objects and references too.
 *
 * When off-heap is worth it:
 * - LARGE, long-lived data: caches, order books, reference data, histories (GBs).
 * - Data shared between processes, or persisted (Q4): Chronicle Map/Queue, Aeron.
 * - Data that goes straight to I/O.
 * The costs: no objects (manual layouts and flyweights), manual lifetime management, harder debugging,
 * and bugs that corrupt memory instead of throwing exceptions. For small or short-lived data, garbage-free
 * on-heap code is simpler and just as fast.
 *
 * Remember:
 * - GC work scales with the number of LIVE OBJECTS. Off-heap data is invisible to the GC.
 * - Use it for large, long-lived or shared data. Use flyweights (algorithms/flyweightcodec) for access.
 * - Libraries (Agrona, Chronicle Map, SBE) make it much less painful.
 */
public final class Q5 {

    static final int COUNT = 5_000_000;

    static final class Order {
        long id;
        long price;
        int quantity;

        Order(long id, long price, int quantity) {
            this.id = id;
            this.price = price;
            this.quantity = quantity;
        }
    }

    static Object live;                                            // keeps the data reachable

    static long fullGcMillis() {
        long before = gcMillis();
        long start = System.nanoTime();
        System.gc();
        long wall = (System.nanoTime() - start) / 1_000_000;
        return Math.max(wall, gcMillis() - before);
    }

    static long gcMillis() {
        long total = 0;
        for (GarbageCollectorMXBean gc : ManagementFactory.getGarbageCollectorMXBeans()) {
            total += gc.getCollectionTime();
        }
        return total;
    }

    public static void main(String[] args) {
        if (args.length > 0) {
            if (args[0].equals("heap")) {
                Order[] orders = new Order[COUNT];
                for (int i = 0; i < COUNT; i++) {
                    orders[i] = new Order(i, 7_200 + i % 50, 10 + i % 90);
                }
                live = orders;
            } else {
                ByteBuffer orders = ByteBuffer.allocateDirect(COUNT * Q2.RECORD_SIZE).order(ByteOrder.nativeOrder());
                for (int i = 0; i < COUNT; i++) {
                    int base = i * Q2.RECORD_SIZE;
                    orders.putLong(base + Q2.ID, i);
                    orders.putLong(base + Q2.PRICE, 7_200 + i % 50);
                    orders.putInt(base + Q2.QUANTITY, 10 + i % 90);
                }
                live = orders;
            }
            fullGcMillis();                                        // the first one also tidies up start-up garbage
            long best = Long.MAX_VALUE;
            for (int i = 0; i < 3; i++) {
                best = Math.min(best, fullGcMillis());
            }
            System.out.println("RESULT " + best);
            return;
        }
        for (String mode : new String[] {"heap", "offheap"}) {
            List<String> output = Jvm.runAndCapture(Q5.class, List.of("-Xmx2g", "-XX:+UseG1GC"), mode);
            String result = output.stream().filter(line -> line.startsWith("RESULT")).findFirst().orElse("RESULT ?");
            System.out.printf("%-8s 5,000,000 orders: a full GC takes %s ms%n", mode, result.substring(7));
        }
        // heap     5,000,000 orders: a full GC takes 43 ms   (5 million objects to trace and move)
        // offheap  5,000,000 orders: a full GC takes 2 ms    (one ByteBuffer object)
    }
}
