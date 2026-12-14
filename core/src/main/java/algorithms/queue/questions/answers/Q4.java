package algorithms.queue.questions.answers;

/**
 * Q4: A growable circular queue.
 *
 * A plain Arrays.copyOf keeps the elements in their array positions. But in a wrapped buffer the
 * LOGICAL order (from head round to tail) isn't the array order:
 *   [E B C D] with head = 1 means the order is B C D E. After copyOf it would be [E B C D _ _ _ _] with
 *   head = 1 and tail = 4, which puts slots 4-7 "between" D and E. Wrong.
 * So copy the elements IN QUEUE ORDER into the new array, starting at index 0, then set head = 0 and
 * tail = count. (ArrayDeque does exactly this, using two System.arraycopy calls.)
 *
 * Remember:
 * - Resizing a circular buffer = "unwrap" it into the new array in logical order.
 * - Doubling keeps offer O(1) amortised, as with ArrayList.
 */
public final class Q4 {

    static final class GrowableQueue<E> {
        private Object[] slots = new Object[2];
        private int head;
        private int tail;
        private int count;

        void offer(E value) {
            if (count == slots.length) {
                grow();
            }
            slots[tail] = value;
            tail = (tail + 1) % slots.length;
            count++;
        }

        private void grow() {
            Object[] bigger = new Object[slots.length * 2];
            for (int i = 0; i < count; i++) {
                bigger[i] = slots[(head + i) % slots.length];   // copy in queue order
            }
            slots = bigger;
            head = 0;
            tail = count;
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
    }

    public static void main(String[] args) {
        GrowableQueue<Integer> queue = new GrowableQueue<>();
        queue.offer(1);
        queue.offer(2);
        queue.poll();                  // head moves to 1
        queue.offer(3);                // wraps to index 0
        queue.offer(4);                // full and wrapped: grows and unwraps
        queue.offer(5);
        StringBuilder sb = new StringBuilder();
        for (Integer v; (v = queue.poll()) != null; ) {
            sb.append(v).append(' ');
        }
        System.out.println(sb.toString().trim());   // 2 3 4 5
    }
}
