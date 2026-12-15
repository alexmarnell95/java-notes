package algorithms.primitivemap.questions.answers;

import algorithms.primitivemap.examples.LongLongHashMap;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Level;
import org.openjdk.jmh.annotations.Mode;
import org.openjdk.jmh.annotations.OperationsPerInvocation;
import org.openjdk.jmh.annotations.OutputTimeUnit;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.Setup;
import org.openjdk.jmh.annotations.State;
import org.openjdk.jol.info.GraphLayout;
import support.Bench;

/**
 * Q5: Putting it together: against HashMap<Long, Long>.
 *
 * 1,000,000 entries, then 1,000 random gets per benchmark call.
 *
 * HashMap<Long, Long>: a table of references to Node objects (32 bytes each), each pointing to a Long key
 * and a Long value (24 bytes each). A get: mix the hash, load the table slot, follow it to the Node
 * (cache miss), follow its key to compare (another miss), follow its value (another). Up to 3-4
 * dependent cache misses on a big map.
 * LongLongHashMap: one long[] with key and value side by side. A get: mix, load the slot (one miss, and
 * the value is in the same cache line), maybe one or two more slots in the same line.
 *
 * Results:
 *   memory: HashMap 88 MB (8 MB table + 32 MB of Nodes + 24 MB of keys + 24 MB of values),
 *           LongLongHashMap 34 MB (2^21 slots x 16 bytes, at 48% load)
 *   get:    HashMap ~20 ns, LongLongHashMap ~3 ns per lookup: about 6 times faster
 *
 * Remember:
 * - Boxed maps: an object per entry, plus key and value objects. 2-3 times the memory, several pointer
 *   chases per lookup, and boxing (Q4).
 * - Primitive open-addressing maps: compact, cache-friendly, allocation-free. Several times faster.
 * - Use them for hot, large, primitive-keyed data: order ids, instrument ids, sequence numbers.
 */
@State(Scope.Benchmark)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.NANOSECONDS)
public class Q5 {

    static final int ENTRIES = 1_000_000;
    static final int LOOKUPS = 1_000;

    Map<Long, Long> boxed;
    LongLongHashMap primitive;
    long[] keys;

    @Setup(Level.Trial)
    public void setUp() {
        boxed = new HashMap<>(ENTRIES * 2);
        primitive = new LongLongHashMap(ENTRIES, -1);
        java.util.Random random = new java.util.Random(7);
        long[] all = new long[ENTRIES];
        for (int i = 0; i < ENTRIES; i++) {
            long key = random.nextLong() & Long.MAX_VALUE;
            all[i] = key;
            boxed.put(key, (long) i);
            primitive.put(key, i);
        }
        keys = new long[LOOKUPS];
        for (int i = 0; i < LOOKUPS; i++) {
            keys[i] = all[random.nextInt(ENTRIES)];
        }
    }

    @Benchmark
    @OperationsPerInvocation(LOOKUPS)
    public long hashMapGet() {
        long sum = 0;
        for (long key : keys) {
            sum += boxed.get(key);
        }
        return sum;
    }

    @Benchmark
    @OperationsPerInvocation(LOOKUPS)
    public long primitiveGet() {
        long sum = 0;
        for (long key : keys) {
            sum += primitive.get(key);
        }
        return sum;
    }

    public static void main(String[] args) {
        Q5 state = new Q5();
        state.setUp();
        System.out.printf("memory for %,d entries: HashMap<Long, Long> %,d bytes, LongLongHashMap %,d bytes%n", ENTRIES,
                GraphLayout.parseInstance(state.boxed).totalSize(), GraphLayout.parseInstance(state.primitive).totalSize());
        Bench.run(Q5.class);
        // memory for 1,000,000 entries: HashMap<Long, Long> 88,388,672 bytes, LongLongHashMap 33,554,488 bytes
        // hashMapGet     ~20 ns/op
        // primitiveGet   ~3.2 ns/op
    }
}
