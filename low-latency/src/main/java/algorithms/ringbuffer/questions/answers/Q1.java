package algorithms.ringbuffer.questions.answers;

/**
 * Q1: Sequences and masks: a single-threaded ring.
 *
 * Instead of head/tail INDEXES that wrap around (core queue Q3), use two SEQUENCES that only ever grow:
 *   tail = how many elements have ever been written
 *   head = how many elements have ever been read
 * The slot for a sequence is sequence % capacity. With a power-of-two capacity, that's sequence & mask
 * (mask = capacity - 1): one AND instruction instead of a division.
 *
 * Full and empty are then trivial, with no wasted slot and no separate count:
 *   size  = tail - head
 *   empty = (tail == head)
 *   full  = (tail - head == capacity)
 *
 * Overflow: a long holds 9.2 x 10^18. At a billion messages a second, that's 292 YEARS. And even if it
 * did wrap, tail - head would still be correct (two's complement subtraction wraps too).
 *
 * Bonus: every element has a unique sequence number, which is useful for detecting gaps, replays and
 * for consumers to say "I've processed up to here" (the Disruptor and Aeron are built on this).
 *
 * Remember:
 * - Ever-increasing long sequences; slot = sequence & (capacity - 1) with a power-of-two capacity.
 * - size = tail - head. Full when size == capacity, empty when tail == head.
 * - long sequences never overflow in practice.
 */
public final class Q1 {

    static final class LongRing {
        private final long[] buffer;
        private final int mask;
        private long head;
        private long tail;

        LongRing(int capacity) {
            if (Integer.bitCount(capacity) != 1) {
                throw new IllegalArgumentException("capacity must be a power of two");
            }
            buffer = new long[capacity];
            mask = capacity - 1;
        }

        boolean offer(long value) {
            if (tail - head == buffer.length) {
                return false;                                    // full
            }
            buffer[(int) (tail & mask)] = value;
            tail++;
            return true;
        }

        /** Returns the next value; check isEmpty() first. */
        long poll() {
            if (tail == head) {
                throw new IllegalStateException("empty");
            }
            long value = buffer[(int) (head & mask)];
            head++;
            return value;
        }

        boolean isEmpty() {
            return tail == head;
        }

        int size() {
            return (int) (tail - head);
        }
    }

    public static void main(String[] args) {
        LongRing ring = new LongRing(4);
        for (long v = 1; v <= 5; v++) {
            System.out.println("offer " + v + ": " + ring.offer(v));
        }
        System.out.println("poll: " + ring.poll() + ", poll: " + ring.poll() + ", size now " + ring.size());
        ring.offer(6);
        ring.offer(7);                                              // these wrap round to slots 0 and 1
        StringBuilder rest = new StringBuilder();
        while (!ring.isEmpty()) {
            rest.append(ring.poll()).append(' ');
        }
        System.out.println("the rest, in order: " + rest.toString().strip());
        System.out.println("sequence 13 goes in slot " + (13 & 3) + " of 4");
        System.out.printf("years to overflow a long at 1 billion messages/s: %,.0f%n", Long.MAX_VALUE / 1e9 / 3600 / 24 / 365);
        // offer 1..4: true, offer 5: false (full)
        // poll: 1, poll: 2, size now 2
        // the rest, in order: 3 4 6 7
        // sequence 13 goes in slot 1 of 4
        // years to overflow a long at 1 billion messages/s: 292
    }
}
