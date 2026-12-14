package algorithms.linkedlist.questions.answers;

import java.util.NoSuchElementException;

/**
 * Q6: Doubly linked list.
 *
 * Each node knows its `prev` and its `next`, so given a node you can unlink it in O(1):
 * node.prev.next = node.next; node.next.prev = node.prev.
 *
 * In a singly linked list, removing the last node means updating the node BEFORE it, and the only way
 * to find that node is to walk from the head: O(n).
 *
 * SENTINELS: dummy head and tail nodes that are always there. Every real node then always has a non-null
 * prev and next, so there are no special cases for "empty", "first" or "last". Every insert and remove
 * is the same four pointer updates.
 *
 * Remember:
 * - Doubly linked + a reference to a node = O(1) removal anywhere. That's what makes an LRU cache O(1).
 * - Sentinel nodes remove almost all the edge cases. Use them.
 * - java.util.LinkedList is doubly linked, so removeLast() is O(1).
 */
public final class Q6 {

    static final class Node<E> {
        E value;
        Node<E> prev;
        Node<E> next;

        Node(E value) {
            this.value = value;
        }
    }

    static final class DoublyLinkedList<E> {
        private final Node<E> head = new Node<>(null);   // sentinel
        private final Node<E> tail = new Node<>(null);   // sentinel
        private int size;

        DoublyLinkedList() {
            head.next = tail;
            tail.prev = head;
        }

        Node<E> addLast(E value) {
            Node<E> node = new Node<>(value);
            node.prev = tail.prev;
            node.next = tail;
            tail.prev.next = node;
            tail.prev = node;
            size++;
            return node;                                  // callers can keep it, to remove it in O(1) later
        }

        void remove(Node<E> node) {
            node.prev.next = node.next;
            node.next.prev = node.prev;
            node.prev = null;
            node.next = null;
            size--;
        }

        E removeLast() {
            if (size == 0) {
                throw new NoSuchElementException();
            }
            Node<E> last = tail.prev;
            remove(last);
            return last.value;
        }

        @Override
        public String toString() {
            StringBuilder sb = new StringBuilder("[");
            for (Node<E> n = head.next; n != tail; n = n.next) {
                sb.append(n.value).append(n.next != tail ? " <-> " : "");
            }
            return sb.append("]").toString();
        }
    }

    public static void main(String[] args) {
        DoublyLinkedList<String> list = new DoublyLinkedList<>();
        list.addLast("a");
        Node<String> b = list.addLast("b");
        list.addLast("c");
        list.addLast("d");
        System.out.println(list);                         // [a <-> b <-> c <-> d]
        list.remove(b);                                   // O(1): no search
        System.out.println(list);                         // [a <-> c <-> d]
        System.out.println("removed " + list.removeLast() + " -> " + list); // removed d -> [a <-> c]
    }
}
