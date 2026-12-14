package algorithms.stack.questions.answers;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Q1: LIFO and the JDK's stacks.
 *
 * LIFO = Last In, First Out: like a stack of plates, you take from the top what was put there last.
 * Operations: push (add to the top), pop (remove from the top), peek (look at the top). All O(1).
 *
 * Uses: the CALL STACK (each method call pushes a frame, and each return pops one), undo/redo, matching
 * brackets (Q4), evaluating expressions (Q5), depth-first search (graphs), and browser "back" history.
 *
 * java.util.Stack is a legacy class (Java 1.0). It extends Vector, so every method is synchronized
 * (slow), and it exposes list methods like add(index) and get(index) that break the stack idea. Use
 * Deque<E> stack = new ArrayDeque<>() instead: push/pop/peek work on the front.
 *
 * Remember:
 * - Stack = LIFO, O(1) push/pop/peek. In Java, use ArrayDeque, never Stack.
 * - ArrayDeque doesn't allow null elements.
 */
public final class Q1 {

    public static void main(String[] args) {
        Deque<String> stack = new ArrayDeque<>();
        stack.push("first");
        stack.push("second");
        stack.push("third");
        System.out.println(stack.peek());   // third
        System.out.println(stack.pop());    // third
        System.out.println(stack.pop());    // second
        System.out.println(stack);          // [first]
    }
}
