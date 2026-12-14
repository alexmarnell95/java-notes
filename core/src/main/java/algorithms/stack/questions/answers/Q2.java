package algorithms.stack.questions.answers;

import java.util.Arrays;
import java.util.NoSuchElementException;

/**
 * Q2: An array-backed stack.
 *
 * `size` is both the number of elements and the index of the next free slot, so the top is
 * elements[size - 1]. When the array is full, copy it into one twice the size. Doubling makes push
 * O(1) AMORTISED: an occasional O(n) copy spread across n cheap pushes.
 *
 * Null out the popped slot: otherwise the array still references the object, and the GC can't free it,
 * even though the stack no longer "contains" it. This is called LOITERING, a small memory leak (jvm Q9).
 *
 * Remember:
 * - Generic arrays: you can't write new E[n]. Use (E[]) new Object[n] with @SuppressWarnings("unchecked").
 *   It's safe because the array never leaves the class.
 * - Grow by DOUBLING (not by +1 or +10) for amortised O(1). ArrayList grows by 1.5x.
 * - Clear references you no longer need in array-based containers.
 */
public final class Q2 {

    static final class ArrayStack<E> {
        private E[] elements;
        private int size;

        @SuppressWarnings("unchecked")
        ArrayStack() {
            elements = (E[]) new Object[2];
        }

        void push(E value) {
            if (size == elements.length) {
                elements = Arrays.copyOf(elements, elements.length * 2);
                System.out.println("  (grew to " + elements.length + ")");
            }
            elements[size++] = value;
        }

        E pop() {
            if (size == 0) {
                throw new NoSuchElementException("stack is empty");
            }
            E value = elements[--size];
            elements[size] = null;            // avoid loitering
            return value;
        }

        E peek() {
            if (size == 0) {
                throw new NoSuchElementException("stack is empty");
            }
            return elements[size - 1];
        }

        boolean isEmpty() {
            return size == 0;
        }

        int size() {
            return size;
        }
    }

    public static void main(String[] args) {
        ArrayStack<Integer> stack = new ArrayStack<>();
        for (int i = 1; i <= 5; i++) {
            stack.push(i);
        }
        System.out.println("peek " + stack.peek() + ", size " + stack.size());  // peek 5, size 5
        while (!stack.isEmpty()) {
            System.out.print(stack.pop() + " ");                                // 5 4 3 2 1
        }
        System.out.println();
    }
}
