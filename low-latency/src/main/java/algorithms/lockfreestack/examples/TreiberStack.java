package algorithms.lockfreestack.examples;

import java.util.concurrent.atomic.AtomicReference;

/**
 * A lock-free stack (Treiber, 1986): a linked list whose head is swapped with compare-and-set.
 *
 * push: new node -> its next = current head -> CAS head from current to the new node; retry on failure.
 * pop:  current head -> CAS head from current to current.next; retry on failure.
 * Safe from the ABA problem because nodes are never reused: the GC won't recycle a node while any
 * thread still holds a reference to it.
 */
public final class TreiberStack<E> {

    private static final class Node<E> {
        final E value;
        final Node<E> next;

        Node(E value, Node<E> next) {
            this.value = value;
            this.next = next;
        }
    }

    private final AtomicReference<Node<E>> head = new AtomicReference<>();

    public void push(E value) {
        Node<E> current;
        Node<E> node;
        do {
            current = head.get();
            node = new Node<>(value, current);
        } while (!head.compareAndSet(current, node));
    }

    /** Returns null if the stack is empty. */
    public E pop() {
        Node<E> current;
        do {
            current = head.get();
            if (current == null) {
                return null;
            }
        } while (!head.compareAndSet(current, current.next));
        return current.value;
    }

    public E peek() {
        Node<E> current = head.get();
        return current == null ? null : current.value;
    }

    public boolean isEmpty() {
        return head.get() == null;
    }

    public static void main(String[] args) {
        TreiberStack<String> stack = new TreiberStack<>();
        stack.push("a");
        stack.push("b");
        System.out.println(stack.pop() + " " + stack.pop() + " " + stack.pop());   // b a null
    }
}
