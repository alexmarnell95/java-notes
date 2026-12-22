package features.collections.examples;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Queue;

/**
 * ArrayDeque: the default stack AND queue. All of these are O(1).
 *
 *            Stack (last in, first out)    Queue (first in, first out)
 *   add      push (at the front)           offer (at the back)
 *   take     pop (throws if empty)         poll (null if empty)
 *   look     peek (null if empty)          peek (null if empty)
 *
 * Why not the old java.util.Stack? It extends Vector, so every call is synchronized (slow, and rarely
 * useful), and callers can break the stack by inserting in the middle: stack.add(0, x). It also iterates
 * from the bottom up. ArrayDeque has none of these problems. It doesn't allow null.
 */
public final class DequeExample {

    public static void main(String[] args) {
        Deque<Integer> stack = new ArrayDeque<>();
        stack.push(1);
        stack.push(2);
        stack.push(3);
        System.out.println("top: " + stack.peek());        // top: 3 (still there)
        while (!stack.isEmpty()) {
            System.out.print(stack.pop() + " ");           // 3 2 1
        }
        System.out.println();

        Queue<Integer> queue = new ArrayDeque<>();
        queue.offer(1);
        queue.offer(2);
        queue.offer(3);
        System.out.println("front: " + queue.peek());      // front: 1 (still there)
        while (!queue.isEmpty()) {
            System.out.print(queue.poll() + " ");          // 1 2 3
        }
        System.out.println();
        System.out.println(queue.poll());                  // null: empty
    }
}
