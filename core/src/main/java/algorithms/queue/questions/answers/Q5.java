package algorithms.queue.questions.answers;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Q5: A queue built from two stacks.
 *
 * `in` receives every offer. `out` serves every poll. When `out` is empty, pop EVERYTHING from `in`
 * and push it onto `out`. That reverses the order, so the oldest element ends up on top.
 *
 * Amortised O(1): one poll may move n elements, but each element is moved from `in` to `out` at most
 * ONCE in its life. Every element costs at most 4 operations in total (push in, pop in, push out,
 * pop out), so n operations cost O(n) altogether: O(1) each on average.
 *
 * Remember:
 * - AMORTISED O(1) = the average over any sequence of operations is O(1), even if one operation is
 *   expensive. ArrayList.add and HashMap.put are amortised O(1) for the same reason.
 * - Only refill `out` when it's EMPTY, or the order breaks.
 */
public final class Q5 {

    static final class TwoStackQueue<E> {
        private final Deque<E> in = new ArrayDeque<>();
        private final Deque<E> out = new ArrayDeque<>();

        void offer(E value) {
            in.push(value);
        }

        E poll() {
            if (out.isEmpty()) {
                while (!in.isEmpty()) {
                    out.push(in.pop());          // reverses the order
                }
            }
            return out.poll();                   // null if both are empty
        }
    }

    public static void main(String[] args) {
        TwoStackQueue<Integer> queue = new TwoStackQueue<>();
        queue.offer(1);
        queue.offer(2);
        queue.offer(3);
        System.out.print(queue.poll() + " ");    // 1 (moves 1, 2, 3 to out)
        queue.offer(4);                           // goes to in
        System.out.print(queue.poll() + " ");    // 2
        System.out.print(queue.poll() + " ");    // 3
        System.out.println(queue.poll());        // 4 (out was empty, so refill)
    }
}
