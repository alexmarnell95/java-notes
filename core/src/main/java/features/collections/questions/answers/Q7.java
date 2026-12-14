package features.collections.questions.answers;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Q7: ArrayDeque as a stack and a queue.
 *
 * A Deque ("deck", double-ended queue) can add and remove at both ends, so it works as either.
 *   STACK (LIFO): push(e), pop(), peek()          all work at the FRONT
 *   QUEUE (FIFO): offer(e) at the back, poll() and peek() at the front
 *
 * Why not java.util.Stack: it extends Vector, so every method is synchronized (slow when you don't need
 * it), and it exposes index-based methods a stack shouldn't have. The Javadoc itself recommends Deque.
 *
 * Remember:
 * - ArrayDeque is the default for both stacks and queues. It's faster than Stack and LinkedList.
 * - ArrayDeque doesn't allow null elements.
 * - Method pairs: add/offer, remove/poll, element/peek. The first of each pair THROWS on failure
 *   (full or empty); the second returns false or null.
 */
public final class Q7 {

    public static void main(String[] args) {
        Deque<String> stack = new ArrayDeque<>();
        stack.push("first");
        stack.push("second");
        stack.push("third");
        System.out.println("stack pop:  " + stack.pop() + ", then " + stack.pop()); // third, then second

        Deque<String> queue = new ArrayDeque<>();
        queue.offer("first");
        queue.offer("second");
        queue.offer("third");
        System.out.println("queue poll: " + queue.poll() + ", then " + queue.poll()); // first, then second

        System.out.println("poll on empty: " + new ArrayDeque<String>().poll());      // null, no exception
    }
}
