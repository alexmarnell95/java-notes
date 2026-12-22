package algorithms.hashmap.examples;

import java.util.Arrays;

/**
 * Open addressing: no linked entries, just arrays. If a slot is taken, try the next one ("linear probing"), wrapping round at
 * the end. A lookup stops at the first EMPTY slot.
 *
 * With primitive arrays there's no boxing and no objects per entry, and neighbours sit together in memory. That's why
 * low-latency libraries (Agrona, Eclipse Collections, fastutil) use it. It must keep some slots free, or searches get long.
 *
 * REMOVE is the tricky part: just emptying a slot would cut the chain, and later keys that had to step over it could no longer
 * be found. So after removing, take each following key out and put it back, up to the next empty slot. (Another way is to
 * mark the slot as "deleted".)
 */
public final class OpenAddressingExample {

    private static final long EMPTY = Long.MIN_VALUE;            // marks a free slot, so it can't be stored

    private final long[] slots;
    private int size;

    OpenAddressingExample(int capacityPowerOfTwo) {
        slots = new long[capacityPowerOfTwo];
        Arrays.fill(slots, EMPTY);                               // the default, 0, is a perfectly good value
    }

    private int home(long value) {
        int h = Long.hashCode(value);
        return (h ^ (h >>> 16)) & (slots.length - 1);
    }

    private int next(int slot) {
        return (slot + 1) & (slots.length - 1);                  // wraps from the last slot to 0
    }

    boolean add(long value) {
        if (size == slots.length - 1) {                          // always keep one empty, so searches can stop
            throw new IllegalStateException("full");
        }
        int slot = home(value);
        while (slots[slot] != EMPTY) {
            if (slots[slot] == value) {
                return false;                                    // already here
            }
            slot = next(slot);
        }
        slots[slot] = value;
        size++;
        return true;
    }

    boolean contains(long value) {
        return find(value) >= 0;
    }

    private int find(long value) {
        for (int slot = home(value); slots[slot] != EMPTY; slot = next(slot)) {
            if (slots[slot] == value) {
                return slot;
            }
        }
        return -1;
    }

    boolean remove(long value) {
        int slot = find(value);
        if (slot < 0) {
            return false;
        }
        slots[slot] = EMPTY;
        size--;
        for (slot = next(slot); slots[slot] != EMPTY; slot = next(slot)) {
            long moved = slots[slot];                            // re-insert everything after it in the chain
            slots[slot] = EMPTY;
            size--;
            add(moved);
        }
        return true;
    }

    public static void main(String[] args) {
        OpenAddressingExample set = new OpenAddressingExample(8);
        set.add(3);
        set.add(11);                                             // 11 & 7 is 3 too: goes in slot 4
        set.add(19);                                             // and again: slot 5
        System.out.println(set.add(11));                         // false
        System.out.println(set.slots[3] + " " + set.slots[4] + " " + set.slots[5]); // 3 11 19
        set.remove(11);                                          // from the middle of the chain
        System.out.println(set.contains(19) + " " + set.contains(11)); // true false
        System.out.println(set.slots[4]);                        // 19: moved up
    }
}
