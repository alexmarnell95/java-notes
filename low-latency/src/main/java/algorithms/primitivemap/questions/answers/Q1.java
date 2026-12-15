package algorithms.primitivemap.questions.answers;

/**
 * Q1: Hash mixing: why key & mask isn't enough.
 *
 * A long -> long open-addressing map needs no objects: parallel (or interleaved) long arrays for keys
 * and values, linear probing, and one reserved key value meaning "empty" (here Long.MIN_VALUE). get()
 * returns a reserved MISSING value instead of null.
 *
 * The slot is (hash & mask). With hash = key itself, only the LOW bits of the key choose the slot. Real
 * keys are often patterned: order ids that are multiples of 1,024 (a sequence number shifted left, an
 * id with a type code in the low bits), prices in ticks, timestamps in ms. Here every key is a multiple
 * of 1,024, so its low 10 bits are always 0, and with a 262,144-slot table they land in only 256
 * different home slots: huge probe runs. Every lookup walks ~200 slots instead of ~1.
 *
 * A MIXING function scrambles the key so that every bit affects the low bits:
 * - Fibonacci hashing: (key * 0x9E3779B97F4A7C15L) >>> (64 - log2(capacity)) (uses the HIGH bits)
 * - Murmur3's fmix64 finaliser (used here and in examples/LongLongHashMap): a few shifts, XORs and
 *   multiplies.
 * It costs a nanosecond or two, and makes the map's speed independent of the key pattern. HashMap's
 * h ^ (h >>> 16) (core hash map Q5) is a weak version of the same idea.
 *
 * Remember:
 * - Open addressing for primitives: key/value arrays, linear probing, a reserved empty key and missing value.
 * - Never use the raw key's low bits: patterned keys collide massively. Mix the hash first.
 * - Mixers: Fibonacci multiply, or Murmur3's fmix64.
 */
public final class Q1 {

    static final long EMPTY = Long.MIN_VALUE;

    static final class ProbeCountingMap {
        final long[] keys;
        final long[] values;
        final int mask;
        final boolean mixed;
        long probes;

        ProbeCountingMap(int capacity, boolean mixed) {
            keys = new long[capacity];
            values = new long[capacity];
            java.util.Arrays.fill(keys, EMPTY);
            mask = capacity - 1;
            this.mixed = mixed;
        }

        int home(long key) {
            if (!mixed) {
                return (int) key & mask;                                   // raw low bits
            }
            key ^= key >>> 33;                                             // Murmur3 fmix64
            key *= 0xff51afd7ed558ccdL;
            key ^= key >>> 33;
            key *= 0xc4ceb9fe1a85ec53L;
            key ^= key >>> 33;
            return (int) key & mask;
        }

        void put(long key, long value) {
            int slot = home(key);
            while (keys[slot] != EMPTY && keys[slot] != key) {
                slot = (slot + 1) & mask;
            }
            keys[slot] = key;
            values[slot] = value;
        }

        long get(long key, long missing) {
            int slot = home(key);
            while (true) {
                probes++;
                if (keys[slot] == key) {
                    return values[slot];
                }
                if (keys[slot] == EMPTY) {
                    return missing;
                }
                slot = (slot + 1) & mask;
            }
        }
    }

    public static void main(String[] args) {
        int count = 100_000;
        for (boolean mixed : new boolean[] {false, true}) {
            ProbeCountingMap map = new ProbeCountingMap(262_144, mixed);
            long start = System.nanoTime();
            for (long i = 1; i <= count; i++) {
                map.put(i * 1_024, i);                                     // patterned keys
            }
            long sum = 0;
            for (long i = 1; i <= count; i++) {
                sum += map.get(i * 1_024, -1);
            }
            long millis = (System.nanoTime() - start) / 1_000_000;
            System.out.printf("%-18s average probes per get %,8.1f   (%,d ms for 100,000 puts + gets, sum %d)%n",
                    mixed ? "Murmur3 mixing:" : "key & mask:", map.probes / (double) count, millis, sum);
        }
        // key & mask:        average probes per get    195.8   (52 ms for 100,000 puts + gets, sum 5000050000)
        // Murmur3 mixing:    average probes per get      1.3   (5 ms for 100,000 puts + gets, sum 5000050000)
    }
}
