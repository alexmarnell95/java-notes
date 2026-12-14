package algorithms.hashmap.questions.answers;

import java.util.Arrays;

/**
 * Q6: Open addressing: a primitive int -> int map.
 *
 * There are no buckets or Entry objects, just two parallel arrays. To put a key, start at its home slot.
 * If that slot holds a different key, try the NEXT slot (LINEAR PROBING), wrapping around, until you
 * find the key or an empty slot. get probes the same way and stops at an empty slot.
 *
 * remove is tricky: just emptying the slot would BREAK the probe chain. A key placed further along (it
 * collided with the removed one) could no longer be found, because the search stops at the new gap.
 * Fixes: a TOMBSTONE marker ("deleted, keep probing"), or "backward shift" deletion that moves the
 * later entries back. This version uses backward shift, so there are never any tombstones.
 *
 * Low latency: Map<Integer, Integer> boxes every key and value (an object each), plus an Entry per
 * mapping, so it creates garbage and scatters memory. Primitive arrays with probing allocate nothing
 * per operation, and neighbouring slots share cache lines, so probing is very fast.
 *
 * Remember:
 * - Open addressing: keys live IN the array, and collisions probe to the next free slot.
 * - Keep the load factor lower (about 0.5-0.7), because probing slows down sharply as the table fills.
 * - Reserve one key value (here Integer.MIN_VALUE) to mean "empty".
 */
public final class Q6 {

    static final class IntIntMap {
        private static final int EMPTY = Integer.MIN_VALUE;
        private final int[] keys;
        private final int[] values;
        private final int mask;
        private int size;

        IntIntMap(int capacityPowerOfTwo) {
            keys = new int[capacityPowerOfTwo];
            values = new int[capacityPowerOfTwo];
            Arrays.fill(keys, EMPTY);
            mask = capacityPowerOfTwo - 1;
        }

        private int home(int key) {
            int h = key * 0x9E3779B9;              // spread the bits (Fibonacci hashing)
            return (h ^ (h >>> 16)) & mask;
        }

        void put(int key, int value) {
            if (size >= keys.length * 0.7) {
                throw new IllegalStateException("too full (a real map would resize)");
            }
            int i = home(key);
            while (keys[i] != EMPTY && keys[i] != key) {
                i = (i + 1) & mask;                // linear probing
            }
            if (keys[i] == EMPTY) {
                keys[i] = key;
                size++;
            }
            values[i] = value;
        }

        int get(int key, int missingValue) {
            for (int i = home(key); keys[i] != EMPTY; i = (i + 1) & mask) {
                if (keys[i] == key) {
                    return values[i];
                }
            }
            return missingValue;
        }

        boolean remove(int key) {
            int i = home(key);
            while (keys[i] != key) {
                if (keys[i] == EMPTY) {
                    return false;
                }
                i = (i + 1) & mask;
            }
            keys[i] = EMPTY;
            size--;
            // backward shift: move later entries in the same run back into the gap if that's allowed
            int gap = i;
            for (int j = (i + 1) & mask; keys[j] != EMPTY; j = (j + 1) & mask) {
                int h = home(keys[j]);
                boolean canMove = gap <= j ? (h <= gap || h > j) : (h <= gap && h > j);
                if (canMove) {
                    keys[gap] = keys[j];
                    values[gap] = values[j];
                    keys[j] = EMPTY;
                    gap = j;
                }
            }
            return true;
        }
    }

    public static void main(String[] args) {
        IntIntMap map = new IntIntMap(16);
        for (int k = 1; k <= 10; k++) {
            map.put(k * 16, k);                    // multiples of 16 collide without good spreading
        }
        System.out.println("get(48) = " + map.get(48, -1));       // 3
        map.remove(16);
        map.remove(32);
        boolean allFound = true;
        for (int k = 3; k <= 10; k++) {
            allFound &= map.get(k * 16, -1) == k;
        }
        System.out.println("after removes, all others still found: " + allFound);   // true
        System.out.println("get(16) = " + map.get(16, -1));                          // -1
    }
}
