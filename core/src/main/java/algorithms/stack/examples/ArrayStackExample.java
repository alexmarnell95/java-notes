package algorithms.stack.examples;

import java.util.Arrays;
import java.util.NoSuchElementException;

/**
 * An array-backed generic stack: LIFO (last in, first out). This is close to what ArrayDeque does.
 * push is O(1) amortised (now and then it copies everything to a bigger array); pop, peek and size are O(1).
 *
 * You can't write new E[8], because E doesn't exist at run time. Either keep an Object[] and cast on the way out (here),
 * or cast the new array once: (E[]) new Object[8].
 *
 * In real code use ArrayDeque, not java.util.Stack, which is synchronized, and lets callers insert in the middle.
 */
public final class ArrayStackExample<E> {

    private Object[] elements = new Object[2];
    private int size;                                       // also the index of the next free slot

    public void push(E value) {
        if (size == elements.length) {
            elements = Arrays.copyOf(elements, size * 2);   // doubling keeps the copies rare
        }
        elements[size++] = value;
    }

    public E pop() {
        E value = peek();
        elements[--size] = null;                            // or the array would keep the object alive: a memory leak
        return value;
    }

    @SuppressWarnings("unchecked")
    public E peek() {
        if (size == 0) {
            throw new NoSuchElementException("stack is empty");
        }
        return (E) elements[size - 1];
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public int size() {
        return size;
    }

    public static void main(String[] args) {
        ArrayStackExample<String> stack = new ArrayStackExample<>();
        stack.push("a");
        stack.push("b");
        stack.push("c");                                    // grows from 2 to 4
        System.out.println(stack.peek() + " " + stack.size()); // c 3
        System.out.println(stack.pop() + stack.pop() + stack.pop());  // cba
        System.out.println(stack.isEmpty());                // true
    }
}
