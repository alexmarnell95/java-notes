package algorithms.linkedlist.questions.answers;

/**
 * Q4: Reverse a list in place.
 *
 * Iterative, with three pointers: previous, current and next. At each node, remember `next`, point
 * current.next BACK at previous, then step forwards. At the end, `previous` is the new head.
 * O(n) time, O(1) space.
 *
 *   null <- 1    2 -> 3 -> null      previous = 1, current = 2
 *   null <- 1 <- 2    3 -> null      previous = 2, current = 3
 *
 * Recursive: reverse the rest of the list, then make the node after this one point back at this one.
 * O(n) stack space.
 *
 * Remember:
 * - Save `next` BEFORE changing current.next, or you lose the rest of the list.
 * - This is the most common linked list interview question. Practise it until you can write it from memory.
 */
public final class Q4 {

    static final class Node {
        final int value;
        Node next;

        Node(int value, Node next) {
            this.value = value;
            this.next = next;
        }
    }

    static Node reverse(Node head) {
        Node previous = null;
        Node current = head;
        while (current != null) {
            Node next = current.next;    // 1. remember the rest
            current.next = previous;     // 2. point backwards
            previous = current;          // 3. step forwards
            current = next;
        }
        return previous;
    }

    static Node reverseRecursive(Node head) {
        if (head == null || head.next == null) {
            return head;                 // 0 or 1 nodes: already reversed
        }
        Node newHead = reverseRecursive(head.next);
        head.next.next = head;           // the node after me points back at me
        head.next = null;
        return newHead;
    }

    static String toString(Node head) {
        StringBuilder sb = new StringBuilder();
        for (Node n = head; n != null; n = n.next) {
            sb.append(n.value).append(n.next != null ? " -> " : "");
        }
        return sb.toString();
    }

    public static void main(String[] args) {
        Node list = new Node(1, new Node(2, new Node(3, new Node(4, null))));
        list = reverse(list);
        System.out.println(toString(list));          // 4 -> 3 -> 2 -> 1
        list = reverseRecursive(list);
        System.out.println(toString(list));          // 1 -> 2 -> 3 -> 4
    }
}
