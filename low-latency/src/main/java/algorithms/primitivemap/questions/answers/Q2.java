package algorithms.primitivemap.questions.answers;

import algorithms.primitivemap.examples.LongLongHashMap;
import java.util.Arrays;

/**
 * Q2: Removal: tombstones vs backward shift.
 *
 * With linear probing, a lookup stops at the first EMPTY slot. So removing an entry by simply emptying its
 * slot would hide any key further along the same probe run (core hash map Q6).
 *
 * TOMBSTONES: mark the slot DELETED instead. Lookups skip tombstones and keep probing; puts may reuse
 * them. Simple, but tombstones pile up with churn (orders added and removed all day): a lookup for a
 * MISSING key must probe past every tombstone until it finds a truly empty slot. The table effectively
 * fills up, even though size() stays small, until a rebuild clears them out.
 *
 * BACKWARD SHIFT: after emptying the slot, walk forward through the run and move back any entry whose
 * home slot is at or before the gap. The table stays exactly as if the removed key had never been
 * inserted: no tombstones, no slowdown, no rebuilds. That's what examples/LongLongHashMap does.
 *
 * The test: a table of 4,096 slots holding ~1,000 live keys, through 1,000,000 cycles of "put a new key,
 * remove an old one". Then count the probes needed to find out that 10,000 missing keys aren't there.
 * Eventually EVERY non-live slot is a tombstone and no EMPTY slot is left: a miss must probe the whole
 * table. The probe loops here are capped at the table size for that reason. (The first version of this
 * answer didn't cap them, and put() looped forever once the last empty slot was gone.)
 *
 * Remember:
 * - Open addressing can't just empty a slot on remove: it breaks probe runs.
 * - Tombstones are simple but accumulate with churn, and slow down every miss, until the table is rebuilt.
 * - Backward-shift deletion keeps the table clean: the better choice for long-running, high-churn maps.
 */
public final class Q2 {

    static final long EMPTY = Long.MIN_VALUE;
    static final long DELETED = Long.MIN_VALUE + 1;

    static final class TombstoneMap {
        final long[] keys = new long[4_096];
        final int mask = keys.length - 1;
        long probes;

        TombstoneMap() {
            Arrays.fill(keys, EMPTY);
        }

        int home(long key) {
            return (int) LongLongHashMapAccess.mix(key) & mask;
        }

        void put(long key) {
            int slot = home(key);
            int firstDeleted = -1;
            for (int probed = 0; probed < keys.length && keys[slot] != EMPTY; probed++) {   // bounded: see below
                if (keys[slot] == key) {
                    return;
                }
                if (keys[slot] == DELETED && firstDeleted < 0) {
                    firstDeleted = slot;
                }
                slot = (slot + 1) & mask;
            }
            keys[firstDeleted >= 0 ? firstDeleted : slot] = key;      // reuse a tombstone if we passed one
        }

        boolean contains(long key) {
            int slot = home(key);
            for (int probed = 0; probed < keys.length; probed++) {
                probes++;
                if (keys[slot] == key) {
                    return true;
                }
                if (keys[slot] == EMPTY) {
                    return false;
                }
                slot = (slot + 1) & mask;                              // skip over tombstones
            }
            return false;                                              // probed the WHOLE table
        }

        void remove(long key) {
            int slot = home(key);
            while (keys[slot] != EMPTY) {
                if (keys[slot] == key) {
                    keys[slot] = DELETED;                              // a tombstone
                    return;
                }
                slot = (slot + 1) & mask;
            }
        }

        int tombstones() {
            int count = 0;
            for (long key : keys) {
                if (key == DELETED) {
                    count++;
                }
            }
            return count;
        }

        int empty() {
            int count = 0;
            for (long key : keys) {
                if (key == EMPTY) {
                    count++;
                }
            }
            return count;
        }
    }

    /** Gives this answer access to the example map's mixing function. */
    static final class LongLongHashMapAccess {
        static long mix(long key) {
            key ^= key >>> 33;
            key *= 0xff51afd7ed558ccdL;
            key ^= key >>> 33;
            key *= 0xc4ceb9fe1a85ec53L;
            key ^= key >>> 33;
            return key;
        }
    }

    public static void main(String[] args) {
        TombstoneMap tombstones = new TombstoneMap();
        LongLongHashMap backwardShift = new LongLongHashMap(1_000, -1);
        for (long key = 0; key < 1_000; key++) {
            tombstones.put(key);
            backwardShift.put(key, key);
        }
        for (long key = 1_000; key < 1_001_000; key++) {
            tombstones.put(key);
            tombstones.remove(key - 1_000);
            backwardShift.put(key, key);
            backwardShift.remove(key - 1_000);
        }
        for (long missing = -1; missing > -10_001; missing--) {
            tombstones.contains(missing);
        }
        System.out.printf("tombstones: %,d live keys, %,d tombstones, %,d empty slots left; %,.1f probes per missing-key lookup%n",
                1_000, tombstones.tombstones(), tombstones.empty(), tombstones.probes / 10_000.0);
        long start = System.nanoTime();
        int found = 0;
        for (long missing = -1; missing > -10_001; missing--) {
            found += backwardShift.containsKey(missing) ? 1 : 0;
        }
        System.out.printf("backward shift: %,d live keys in %,d slots, no tombstones; 10,000 missing-key lookups took %,d us (found %d)%n",
                backwardShift.size(), backwardShift.capacity(), (System.nanoTime() - start) / 1_000, found);
        // tombstones: 1,000 live keys, 3,096 tombstones, 0 empty slots left; 4,096.0 probes per missing-key lookup
        // backward shift: 1,000 live keys in 2,048 slots, no tombstones; 10,000 missing-key lookups took 455 us (found 0)
        // Every miss in the tombstone map scans the ENTIRE table.
    }
}
