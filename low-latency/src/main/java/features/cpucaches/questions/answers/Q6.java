package features.cpucaches.questions.answers;

import java.util.concurrent.TimeUnit;
import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Level;
import org.openjdk.jmh.annotations.Mode;
import org.openjdk.jmh.annotations.OutputTimeUnit;
import org.openjdk.jmh.annotations.Param;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.Setup;
import org.openjdk.jmh.annotations.State;
import support.Bench;

/**
 * Q6: Putting it together: arrays of objects vs arrays of fields.
 *
 * ARRAY OF STRUCTS (AoS): Order[] holds references to Order objects. Summing the quantities follows one
 * reference per order (to wherever that object is), and loads its whole 48-byte object to use a 4-byte
 * quantity: fewer than 2 useful quantities per 64-byte cache line.
 *
 * STRUCT OF ARRAYS (SoA): one array per field. Summing the quantities scans ONE int[]: 16 quantities per
 * cache line, sequential, prefetched, and the JIT can use SIMD instructions to add several at once.
 *
 * "shuffled" = the Order objects were created in a random order compared with their position in the
 * array, as happens in a long-running program where objects are created at different times. Then every
 * reference points somewhere unpredictable.
 *
 * Results (1,000,000 orders, time per full sum):
 *   objects (created in order)    ~2.7 ms
 *   objects (shuffled)            ~8 ms
 *   separate quantity int[]       ~0.1 ms      25-80 times faster
 *
 * When it's worth it: hot loops over many items that each read only a few fields (pricing, risk, order
 * books, game entities, analytics). The cost: less readable code, no single object to pass around.
 * Low-latency libraries often use flyweights over one buffer (see algorithms/flyweightcodec, SBE) to get
 * the compact layout with an object-like API. (Project Valhalla's value classes aim to give this layout
 * to ordinary-looking objects in a future Java.)
 *
 * Remember:
 * - Objects scattered in memory = pointer chasing + wasted bytes in each cache line.
 * - Hot loops that read one or two fields: one array per field (struct of arrays).
 * - Measure first. For most code, objects are fine.
 */
@State(Scope.Benchmark)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.MICROSECONDS)
public class Q6 {

    static final class Order {
        long id;
        long price;
        int quantity;
        int side;
        long timestamp;
    }

    static final int N = 1_000_000;

    @Param({"inOrder", "shuffled"})
    public String objectPlacement;

    Order[] orders;
    int[] quantities;
    long[] prices;

    @Setup(Level.Trial)
    public void setUp() {
        Order[] created = new Order[N];
        for (int i = 0; i < N; i++) {
            created[i] = new Order();
            created[i].quantity = i % 100;
            created[i].price = i;
        }
        orders = new Order[N];
        quantities = new int[N];
        prices = new long[N];
        int[] position = new int[N];
        for (int i = 0; i < N; i++) {
            position[i] = i;
        }
        if (objectPlacement.equals("shuffled")) {
            java.util.Random random = new java.util.Random(3);
            for (int i = N - 1; i > 0; i--) {
                int j = random.nextInt(i + 1);
                int tmp = position[i];
                position[i] = position[j];
                position[j] = tmp;
            }
        }
        for (int i = 0; i < N; i++) {
            orders[i] = created[position[i]];
            quantities[i] = orders[i].quantity;
            prices[i] = orders[i].price;
        }
    }

    @Benchmark
    public long sumQuantityFromObjects() {
        long total = 0;
        for (Order order : orders) {
            total += order.quantity;
        }
        return total;
    }

    @Benchmark
    public long sumQuantityFromArray() {
        long total = 0;
        for (int quantity : quantities) {
            total += quantity;
        }
        return total;
    }

    public static void main(String[] args) {
        Bench.run(Q6.class);
        // sumQuantityFromArray    (either)     ~105-115 us   (the int[] is the same in both cases)
        // sumQuantityFromObjects  inOrder      ~2,700 us
        // sumQuantityFromObjects  shuffled     ~8,000 us
    }
}
