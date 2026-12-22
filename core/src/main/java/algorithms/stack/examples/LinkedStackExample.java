package algorithms.stack.examples;

import java.util.NoSuchElementException;

/**
 * A stack made of linked nodes: push and pop at the HEAD, both O(1). The nodes can be a record, because they never
 * change: pushing makes a new one that points at the old top.
 *
 * Array or linked? The array version (ArrayStackExample) uses less memory and is faster, but now and then a push has to
 * copy everything to grow. The linked version never does, but creates an object for every push. Use the array one by
 * default.
 */
public final class LinkedStackExample<E> {

    private record Node<E>(E value, Node<E> below) {
    }

    private Node<E> top;

    void push(E value) {
        top = new Node<>(value, top);
    }

    E pop() {
        E value = peek();
        top = top.below();                      // the old top is now unreachable: the GC will take it
        return value;
    }

    E peek() {
        if (top == null) {
            throw new NoSuchElementException("stack is empty");
        }
        return top.value();
    }

    boolean isEmpty() {
        return top == null;
    }

    public static void main(String[] args) {
        LinkedStackExample<String> undo = new LinkedStackExample<>();
        undo.push("typed a");
        undo.push("typed b");
        System.out.println(undo.pop());         // typed b
        System.out.println(undo.peek());        // typed a
        undo.pop();
        System.out.println(undo.isEmpty());     // true
        try {
            undo.pop();
        } catch (NoSuchElementException e) {
            System.out.println(e.getMessage()); // stack is empty
        }
    }
}
