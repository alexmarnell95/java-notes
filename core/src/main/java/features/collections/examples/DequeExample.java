package features.collections.examples;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Queue;

/**
 * ArrayDeque: the default stack AND queue.
 */
public final class DequeExample {

    public static void main(String[] args) {
        Deque<Integer> stack = new ArrayDeque<>();   // LIFO
        stack.push(1);
        stack.push(2);
        System.out.println(stack.peek() + " " + stack.pop() + " " + stack.pop()); // 2 2 1

        Queue<Integer> queue = new ArrayDeque<>();   // FIFO
        queue.offer(1);
        queue.offer(2);
        System.out.println(queue.peek() + " " + queue.poll() + " " + queue.poll()); // 1 1 2
    }
}
