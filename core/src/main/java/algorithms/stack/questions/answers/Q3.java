package algorithms.stack.questions.answers;

import java.util.NoSuchElementException;

/**
 * Q3: A linked stack.
 *
 * Push = addFirst, pop = removeFirst on a singly linked list. Both are O(1) in the WORST case, with
 * no resizing ever.
 *
 *                   array stack (Q2)                 linked stack
 *   push            O(1) amortised (copy when full)  O(1) always
 *   memory          compact array, cache-friendly    a node (~16-24 bytes) per element, scattered
 *   speed           usually faster                   more allocation and GC work
 *
 * Choose: the array version almost always (it's what ArrayDeque does). The linked one only when an
 * occasional resize pause is unacceptable, or when nodes are shared (immutable persistent stacks in
 * functional programming).
 *
 * Remember:
 * - Both are O(1). The real difference is constant factors: memory layout and allocation.
 */
public final class Q3 {

    static final class LinkedStack<E> {
        private record Node<E>(E value, Node<E> next) {
        }

        private Node<E> top;
        private int size;

        void push(E value) {
            top = new Node<>(value, top);
            size++;
        }

        E pop() {
            if (top == null) {
                throw new NoSuchElementException("stack is empty");
            }
            E value = top.value();
            top = top.next();
            size--;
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
    }

    public static void main(String[] args) {
        LinkedStack<String> undo = new LinkedStack<>();
        undo.push("type 'hello'");
        undo.push("make bold");
        undo.push("delete word");
        System.out.println("undo: " + undo.pop());   // delete word
        System.out.println("undo: " + undo.pop());   // make bold
        System.out.println("next: " + undo.peek());  // type 'hello'
        System.out.println("size: " + undo.size);    // 1
    }
}
