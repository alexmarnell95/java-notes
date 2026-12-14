package algorithms.stack.examples;

import java.util.Arrays;
import java.util.NoSuchElementException;

/**
 * An array-backed generic stack: push/pop/peek O(1) (push amortised). This is what ArrayDeque does.
 */
public final class ArrayStackExample<E> {

    private Object[] elements = new Object[8];
    private int size;

    public void push(E value) {
        if (size == elements.length) {
            elements = Arrays.copyOf(elements, size * 2);   // grow by doubling
        }
        elements[size++] = value;
    }

    @SuppressWarnings("unchecked")
    public E pop() {
        if (size == 0) {
            throw new NoSuchElementException();
        }
        E value = (E) elements[--size];
        elements[size] = null;                              // let the GC reclaim it
        return value;
    }

    @SuppressWarnings("unchecked")
    public E peek() {
        if (size == 0) {
            throw new NoSuchElementException();
        }
        return (E) elements[size - 1];
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public static void main(String[] args) {
        ArrayStackExample<String> stack = new ArrayStackExample<>();
        stack.push("a");
        stack.push("b");
        stack.push("c");
        System.out.println(stack.pop() + stack.pop() + stack.pop());  // cba
    }
}
