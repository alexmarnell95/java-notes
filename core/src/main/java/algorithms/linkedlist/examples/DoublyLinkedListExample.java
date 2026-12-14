package algorithms.linkedlist.examples;

/**
 * A doubly linked list with sentinel head/tail nodes: O(1) insert and remove at either end or at a known node.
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
        Node node = new Node(value);
        node.next = head.next;
        node.prev = head;
        head.next.prev = node;
        head.next = node;
        return node;
    }

    void unlink(Node node) {
        node.prev.next = node.next;
        node.next.prev = node.prev;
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
        list.addFirst("c");
        Node b = list.addFirst("b");
        list.addFirst("a");
        System.out.println(list);   // a b c
        list.unlink(b);             // O(1)
        System.out.println(list);   // a c
    }
}
