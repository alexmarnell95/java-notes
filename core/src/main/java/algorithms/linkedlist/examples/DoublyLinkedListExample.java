package algorithms.linkedlist.examples;

import java.util.NoSuchElementException;

/**
 * A doubly linked list with sentinel head/tail nodes: O(1) insert and remove at either end or at a known node.
 *
 * - A singly linked list can't remove its LAST node in O(1): it has to walk from the head to find the one before.
 *   Here that's just node.prev.
 * - The sentinels are dummy nodes that are always there, so every real node has a neighbour on both sides. No checks
 *   for null, an empty list, or the first or last node.
 */
public final class DoublyLinkedListExample {

    static final class Node {
        final String value;
        Node prev;
        Node next;

        Node(String value) {
            this.value = value;
        }
    }

    private final Node head = new Node(null);   // sentinels: never removed
    private final Node tail = new Node(null);

    DoublyLinkedListExample() {
        head.next = tail;
        tail.prev = head;
    }

    Node addFirst(String value) {
        return insertBetween(head, value, head.next);
    }

    Node addLast(String value) {
        return insertBetween(tail.prev, value, tail);
    }

    private Node insertBetween(Node before, String value, Node after) {
        Node node = new Node(value);            // four links to set: two in the new node, one in each neighbour
        node.prev = before;
        node.next = after;
        before.next = node;
        after.prev = node;
        return node;                            // so the caller can unlink it later, in O(1)
    }

    void unlink(Node node) {
        node.prev.next = node.next;             // the neighbours now skip over it
        node.next.prev = node.prev;
    }

    String removeLast() {
        if (tail.prev == head) {                // nothing between the sentinels
            throw new NoSuchElementException("list is empty");
        }
        Node last = tail.prev;
        unlink(last);
        return last.value;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (Node n = head.next; n != tail; n = n.next) {
            sb.append(n.value).append(' ');
        }
        return sb.toString().trim();
    }

    public static void main(String[] args) {
        DoublyLinkedListExample list = new DoublyLinkedListExample();
        Node b = list.addFirst("b");
        list.addFirst("a");
        list.addLast("c");
        list.addLast("d");
        System.out.println(list);               // a b c d
        list.unlink(b);                         // O(1)
        System.out.println(list);               // a c d
        System.out.println(list.removeLast() + ", left: " + list); // d, left: a c
    }
}
