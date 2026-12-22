package algorithms.queue.examples;

import java.util.Arrays;

/**
 * A bounded circular buffer (ring buffer) of ints: head and tail wrap around a fixed array.
 *
 * FULL or EMPTY? In both cases head and tail point at the same slot. Either keep a separate count, or do what's done here:
 * let head and tail count upwards for ever, and only wrap when choosing a slot. Then tail - head is the size.
 *
 * Wrapping is index % capacity, or index & (capacity - 1) if the capacity is a power of two, which is faster.
 *
 * Low-latency systems like it because everything is allocated once (no garbage), the elements sit together in memory, and
 * one reader and one writer can share it without locks.
 */
public final class CircularBufferExample {

    private final int[] slots;
    private final int mask;
    private long head;          // total number polled
    private long tail;          // total number offered

    CircularBufferExample(int capacityPowerOfTwo) {
        if (Integer.bitCount(capacityPowerOfTwo) != 1) {
            throw new IllegalArgumentException("capacity must be a power of two");
        }
        slots = new int[capacityPowerOfTwo];
        mask = capacityPowerOfTwo - 1;
    }

    boolean offer(int value) {
        if (tail - head == slots.length) {
            return false;                        // full
        }
        slots[(int) (tail++ & mask)] = value;
        return true;
    }

    int poll() {
        if (head == tail) {
            throw new IllegalStateException("empty");
        }
        return slots[(int) (head++ & mask)];
    }

    boolean isEmpty() {
        return head == tail;
    }

    @Override
    public String toString() {
        return Arrays.toString(slots) + " read slot " + (head & mask) + ", write slot " + (tail & mask) + ", size " + (tail - head);
    }

    public static void main(String[] args) {
        CircularBufferExample ring = new CircularBufferExample(4);
        for (int i = 1; i <= 4; i++) {
            ring.offer(i);
        }
        System.out.println(ring);                 // [1, 2, 3, 4] read slot 0, write slot 0, size 4
        System.out.println(ring.offer(5));        // false: full
        System.out.println(ring.poll());          // 1
        System.out.println(ring.offer(6));        // true: reuses slot 0
        System.out.println(ring);                 // [6, 2, 3, 4] read slot 1, write slot 1, size 4
        while (!ring.isEmpty()) {
            System.out.print(ring.poll() + " ");  // 2 3 4 6
        }
        System.out.println();
    }
}
