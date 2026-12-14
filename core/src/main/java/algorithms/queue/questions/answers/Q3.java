package algorithms.queue.questions.answers;

/**
 * Q3: A bounded circular buffer.
 *
 * A fixed array, with `head` (the next slot to read) and `tail` (the next slot to write). Both move
 * forwards and WRAP AROUND to 0 at the end, so the freed slots are reused and nothing ever shifts.
 *
 *   capacity 4:  [ _ B C _ ]   head = 1, tail = 3
 *   offer D, E:  [ E B C D ]   tail wrapped round to index 1 == head, so it's full
 *
 * Full vs empty: in both cases head == tail. Keep a separate `count` (simplest), or leave one slot
 * always unused, or use ever-increasing long sequence numbers and compare tail - head with the capacity.
 *
 * Low latency: everything is allocated up front (no garbage), there's no resizing (predictable timing),
 * the array is contiguous (cache-friendly), and a bounded size gives natural BACK-PRESSURE. The LMAX
 * Disruptor and Agrona's ring buffers are circular buffers with power-of-two sizes, using
 * index & (size - 1) instead of %.
 *
 * Remember:
 * - index = (index + 1) % capacity wraps around. With a power-of-two capacity, & (capacity - 1) is cheaper.
 * - head == tail is ambiguous. Track a count, or use sequence numbers.
 * - Null out polled slots if the elements are objects.
 */
public final class Q3 {

    static final class CircularBuffer<E> {
        private final Object[] slots;
        private int head;
        private int tail;
        private int count;

        CircularBuffer(int capacity) {
            slots = new Object[capacity];
        }

        boolean offer(E value) {
            if (count == slots.length) {
                return false;                         // full: the caller decides what to do
            }
            slots[tail] = value;
            tail = (tail + 1) % slots.length;         // wrap around
            count++;
            return true;
        }

        @SuppressWarnings("unchecked")
        E poll() {
            if (count == 0) {
                return null;
            }
            E value = (E) slots[head];
            slots[head] = null;
            head = (head + 1) % slots.length;
            count--;
            return value;
        }

        @Override
        public String toString() {
            return java.util.Arrays.toString(slots) + " head=" + head + " tail=" + tail + " count=" + count;
        }
    }

    public static void main(String[] args) {
        CircularBuffer<String> buffer = new CircularBuffer<>(4);
        for (String s : new String[] {"A", "B", "C"}) {
            buffer.offer(s);
        }
        buffer.poll();                                // A
        System.out.println(buffer);                   // [null, B, C, null] head=1 tail=3 count=2
        buffer.offer("D");
        buffer.offer("E");                            // wraps round to index 0
        System.out.println(buffer);                   // [E, B, C, D] head=1 tail=1 count=4
        System.out.println("offer F when full: " + buffer.offer("F"));      // false
        System.out.println(buffer.poll() + buffer.poll() + buffer.poll() + buffer.poll()); // BCDE
    }
}
