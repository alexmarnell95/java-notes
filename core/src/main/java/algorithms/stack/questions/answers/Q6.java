package algorithms.stack.questions.answers;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Q6: A stack with O(1) min().
 *
 * Keep a SECOND stack holding "the minimum so far" at every level. On push, push
 * min(value, current minimum) onto it. On pop, pop both. The top of the min stack is always the minimum
 * of everything still in the main stack. Nothing is ever searched.
 *
 * Remember:
 * - Trade memory for time: store extra information as you go, so queries are O(1) instead of O(n).
 * - Optimisation: only push onto the min stack when value <= the current min, and only pop it when the
 *   popped value equals the min.
 */
public final class Q6 {

    static final class MinStack {
        private final Deque<Integer> values = new ArrayDeque<>();
        private final Deque<Integer> mins = new ArrayDeque<>();

        void push(int value) {
            values.push(value);
            mins.push(mins.isEmpty() ? value : Math.min(value, mins.peek()));
        }

        int pop() {
            mins.pop();
            return values.pop();
        }

        int min() {
            return mins.peek();
        }
    }

    public static void main(String[] args) {
        MinStack stack = new MinStack();
        stack.push(5);
        stack.push(3);
        stack.push(7);
        stack.push(2);
        System.out.println("min " + stack.min());   // 2
        stack.pop();
        System.out.println("min " + stack.min());   // 3
        stack.pop();
        stack.pop();
        System.out.println("min " + stack.min());   // 5
    }
}
