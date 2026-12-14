package algorithms.hashmap.questions.answers;

import java.util.HashMap;
import java.util.Map;

/**
 * Q5: Bad hash codes, hash spreading and power-of-two sizes.
 *
 * If every key has the SAME hashCode, they all land in one bucket. The map becomes a list, and get is
 * O(n). Java 8+ HashMap turns a bucket with more than 8 entries (in a table of at least 64) into a
 * RED-BLACK TREE, so the worst case is O(log n), not O(n). But that only works well if the keys are
 * Comparable, and it's still much slower than a good hashCode.
 *
 * POWER-OF-TWO size: hash & (n - 1) is a single fast AND instruction, while % needs a slow division.
 * It's always non-negative too.
 * SPREADING, h ^ (h >>> 16): with a mask, only the LOW bits of the hash pick the bucket. Some hashCodes
 * differ only in their high bits (e.g. Float keys, or multiples of 65536), and they would all collide.
 * XOR-ing the high half into the low half lets those bits count too.
 *
 * Remember:
 * - A good hashCode spreads keys evenly. Objects.hash(...) and records' generated hashCode are fine.
 * - A constant or poor hashCode is legal, but turns O(1) into O(n) (or O(log n) with treeification).
 * - Power-of-two tables + mask + spreading is the standard design. Ring buffers use the same mask trick.
 */
public final class Q5 {

    record GoodKey(int id) {
    }

    record BadKey(int id) {
        @Override
        public int hashCode() {
            return 42;                       // legal, but every key collides
        }
    }

    static long timeGets(Map<Object, Integer> map, Object[] keys) {
        long start = System.nanoTime();
        long sum = 0;
        for (Object key : keys) {
            sum += map.get(key);
        }
        if (sum < 0) {
            System.out.println(sum);         // stop the JIT removing the loop
        }
        return (System.nanoTime() - start) / 1_000_000;
    }

    public static void main(String[] args) {
        int n = 20_000;
        Map<Object, Integer> good = new HashMap<>();
        Map<Object, Integer> bad = new HashMap<>();
        Object[] goodKeys = new Object[n];
        Object[] badKeys = new Object[n];
        for (int i = 0; i < n; i++) {
            goodKeys[i] = new GoodKey(i);
            badKeys[i] = new BadKey(i);
            good.put(goodKeys[i], i);
            bad.put(badKeys[i], i);
        }
        System.out.println("good hashCode: " + timeGets(good, goodKeys) + " ms for " + n + " gets");
        System.out.println("constant hashCode: " + timeGets(bad, badKeys) + " ms for " + n + " gets (one huge bucket)");

        int h = 0x0001_0000;                 // differs from 0x0002_0000 only in the high bits
        int h2 = 0x0002_0000;
        System.out.println("without spreading: buckets " + (h & 15) + " and " + (h2 & 15));                         // 0 and 0
        System.out.println("with spreading:    buckets " + ((h ^ (h >>> 16)) & 15) + " and " + ((h2 ^ (h2 >>> 16)) & 15)); // 1 and 2
    }
}
