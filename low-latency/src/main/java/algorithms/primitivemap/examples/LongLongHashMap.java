package algorithms.primitivemap.examples;

/**
 * An open-addressing long -> long hash map (the finished version from the questions).
 *
 * - Keys and values in one long[]: key at 2i, value at 2i + 1. A key and its value share a cache line.
 * - Linear probing, power-of-two capacity, and a MIXING function so that patterned keys spread out (Q1).
 * - Removal by backward shift: no tombstones, so lookups never slow down with churn (Q2).
 * - Doubles when it passes the load factor (Q3): pre-size it to avoid that in the hot path.
 * - One key value (EMPTY_KEY = Long.MIN_VALUE) is reserved to mark empty slots.
 * - get() returns missingValue for absent keys: no boxing, no null.
 * Not thread-safe.
 */
public final class LongLongHashMap {

    public static final long EMPTY_KEY = Long.MIN_VALUE;

    private final long missingValue;
    private final float loadFactor;
    private long[] entries;
    private int mask;              // capacity - 1
    private int size;
    private int resizeThreshold;

    public LongLongHashMap(int expectedSize, long missingValue) {
        this.missingValue = missingValue;
        this.loadFactor = 0.6f;
        int capacity = Integer.highestOneBit(Math.max(4, (int) (expectedSize / loadFactor)) - 1) << 1;
        allocate(capacity);
    }

    private void allocate(int capacity) {
        entries = new long[capacity * 2];
        for (int i = 0; i < entries.length; i += 2) {
            entries[i] = EMPTY_KEY;
        }
        mask = capacity - 1;
        resizeThreshold = (int) (capacity * loadFactor);
    }

    /** Murmur3's 64-bit finaliser: every input bit affects every output bit. */
    static long mix(long key) {
        key ^= key >>> 33;
        key *= 0xff51afd7ed558ccdL;
        key ^= key >>> 33;
        key *= 0xc4ceb9fe1a85ec53L;
        key ^= key >>> 33;
        return key;
    }

    private int slot(long key) {
        return (int) mix(key) & mask;
    }

    public long get(long key) {
        int slot = slot(key);
        while (true) {
            long existing = entries[slot * 2];
            if (existing == key) {
                return entries[slot * 2 + 1];
            }
            if (existing == EMPTY_KEY) {
                return missingValue;
            }
            slot = (slot + 1) & mask;
        }
    }

    public boolean containsKey(long key) {
        int slot = slot(key);
        while (true) {
            long existing = entries[slot * 2];
            if (existing == key) {
                return true;
            }
            if (existing == EMPTY_KEY) {
                return false;
            }
            slot = (slot + 1) & mask;
        }
    }

    /** Returns the previous value, or missingValue. */
    public long put(long key, long value) {
        if (key == EMPTY_KEY) {
            throw new IllegalArgumentException("this key value is reserved: " + key);
        }
        int slot = slot(key);
        while (true) {
            long existing = entries[slot * 2];
            if (existing == key) {
                long old = entries[slot * 2 + 1];
                entries[slot * 2 + 1] = value;
                return old;
            }
            if (existing == EMPTY_KEY) {
                entries[slot * 2] = key;
                entries[slot * 2 + 1] = value;
                if (++size > resizeThreshold) {
                    resize();
                }
                return missingValue;
            }
            slot = (slot + 1) & mask;
        }
    }

    /** Returns the removed value, or missingValue. */
    public long remove(long key) {
        int slot = slot(key);
        while (true) {
            long existing = entries[slot * 2];
            if (existing == EMPTY_KEY) {
                return missingValue;
            }
            if (existing == key) {
                long old = entries[slot * 2 + 1];
                shiftBack(slot);
                size--;
                return old;
            }
            slot = (slot + 1) & mask;
        }
    }

    /** Backward-shift deletion: pull later entries of the probe run back into the gap. */
    private void shiftBack(int gap) {
        int slot = gap;
        while (true) {
            slot = (slot + 1) & mask;
            long key = entries[slot * 2];
            if (key == EMPTY_KEY) {
                break;
            }
            int home = slot(key);
            // move it back if its home is not in (gap, slot], taking wrap-around into account
            boolean canMove = gap <= slot ? (home <= gap || home > slot) : (home <= gap && home > slot);
            if (canMove) {
                entries[gap * 2] = key;
                entries[gap * 2 + 1] = entries[slot * 2 + 1];
                gap = slot;
            }
        }
        entries[gap * 2] = EMPTY_KEY;
        entries[gap * 2 + 1] = 0;
    }

    private void resize() {
        long[] old = entries;
        allocate((mask + 1) * 2);
        size = 0;
        for (int i = 0; i < old.length; i += 2) {
            if (old[i] != EMPTY_KEY) {
                put(old[i], old[i + 1]);
            }
        }
    }

    public int size() {
        return size;
    }

    public int capacity() {
        return mask + 1;
    }

    /** Calls the consumer for every entry, with no iterator or boxing. */
    public void forEach(LongLongConsumer consumer) {
        for (int i = 0; i < entries.length; i += 2) {
            if (entries[i] != EMPTY_KEY) {
                consumer.accept(entries[i], entries[i + 1]);
            }
        }
    }

    public void clear() {
        for (int i = 0; i < entries.length; i += 2) {
            entries[i] = EMPTY_KEY;
        }
        size = 0;
    }

    @FunctionalInterface
    public interface LongLongConsumer {
        void accept(long key, long value);
    }

    public static void main(String[] args) {
        LongLongHashMap positions = new LongLongHashMap(16, -1);
        positions.put(1_001, 500);
        positions.put(1_002, -200);
        positions.put(1_001, 700);                                    // replaces
        System.out.println(positions.get(1_001) + " " + positions.get(9_999) + " size " + positions.size());   // 700 -1 size 2
        positions.remove(1_001);
        positions.forEach((key, value) -> System.out.println(key + " -> " + value));                          // 1002 -> -200
    }
}
