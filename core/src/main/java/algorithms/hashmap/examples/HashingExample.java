package algorithms.hashmap.examples;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;

/**
 * From a key to its value:
 *   1. hashCode() turns the key into an int.
 *   2. SPREAD it: h ^ (h >>> 16) mixes the high bits into the low ones, because step 3 only uses the low bits.
 *   3. hash & (buckets - 1) gives the bucket. It's a fast %, and never negative, but only for a power-of-two size.
 *   4. Walk the few entries in that bucket, comparing with equals().
 *
 * COLLISION: two different keys in the same bucket. get and put are O(1) on average, and O(n) if everything lands in one
 * bucket. Java's HashMap turns a bucket of 8 or more into a balanced tree: O(log n), if the keys are Comparable.
 *
 * Equal keys must have equal hash codes, or the map would look in the wrong bucket and never find them.
 *
 * LOAD FACTOR 0.75: when the map is 75% full, the array doubles and every entry moves to its new bucket (the bucket depends
 * on the size). If you know you'll have lots, HashMap.newHashMap(expected) avoids the repeated resizing.
 */
public final class HashingExample {

    static int bucket(Object key, int buckets) {
        int h = key.hashCode();
        return (h ^ (h >>> 16)) & (buckets - 1);
    }

    /** Always the same hash: legal, but it turns the map into one long list. */
    record SlowKey(int id) {
        @Override
        public int hashCode() {
            return 1;
        }
    }

    record NormalKey(int id) {
    }

    static long timeLookups(List<?> keys) {
        Map<Object, Boolean> map = new HashMap<>();
        for (Object key : keys) {
            map.put(key, true);
        }
        long start = System.nanoTime();
        for (Object key : keys) {
            map.get(key);
        }
        return (System.nanoTime() - start) / 1_000;
    }

    public static void main(String[] args) {
        for (String key : List.of("cat", "dog", "Ea", "FB")) {
            System.out.println(key + ": hash " + key.hashCode() + ", bucket " + bucket(key, 8));
        }
        // cat: hash 98262, bucket 7
        // dog: hash 99644, bucket 5
        // Ea: hash 2236, bucket 4
        // FB: hash 2236, bucket 4
        System.out.println(-7 % 8 + " " + (-7 & 7));                  // -7 1: why not just use %

        System.out.println(bucket("cat", 16) + " " + bucket("cat", 32)); // 7 23: moves when the table grows

        List<NormalKey> normal = IntStream.range(0, 5_000).mapToObj(NormalKey::new).toList();
        List<SlowKey> slow = IntStream.range(0, 5_000).mapToObj(SlowKey::new).toList();
        System.out.println("normal keys: " + timeLookups(normal) + " us");
        System.out.println("same hash:   " + timeLookups(slow) + " us");  // far slower
    }
}
