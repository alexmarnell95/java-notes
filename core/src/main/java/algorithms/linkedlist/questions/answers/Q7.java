package algorithms.linkedlist.questions.answers;

/**
 * Q7: Merge two sorted lists.
 *
 * The same idea as merging arrays (twopointers Q5), but instead of copying values you RE-LINK nodes:
 * keep a `tail` of the merged list and attach whichever front node is smaller. A DUMMY head means the
 * first attachment isn't a special case: the answer is dummy.next.
 * When one list runs out, attach the rest of the other in one step. O(n + m) time, O(1) extra space.
 *
 * Remember:
 * - A dummy (sentinel) head node removes the "is the result still empty?" check.
 * - Merging linked lists needs no extra memory, which is why merge sort suits linked lists so well.
 */
public final class Q7 {

    static final class Node {
        final int value;
        Node next;

        Node(int value, Node next) {
            this.value = value;
            this.next = next;
        }
    }

    static Node merge(Node a, Node b) {
        Node dummy = new Node(0, null);
        Node tail = dummy;
        while (a != null && b != null) {
            if (a.value <= b.value) {
                tail.next = a;
                a = a.next;
            } else {
                tail.next = b;
                b = b.next;
            }
            tail = tail.next;
        }
        tail.next = a != null ? a : b;       // attach whatever is left
        return dummy.next;
    }

    static Node of(int... values) {
        Node head = null;
        for (int i = values.length - 1; i >= 0; i--) {
            head = new Node(values[i], head);
        }
        return head;
    }

    static String toString(Node head) {
        StringBuilder sb = new StringBuilder();
        for (Node n = head; n != null; n = n.next) {
            sb.append(n.value).append(n.next != null ? " -> " : "");
        }
        return sb.toString();
    }

    public static void main(String[] args) {
        System.out.println(toString(merge(of(1, 4, 7), of(2, 3, 8, 9))));   // 1 -> 2 -> 3 -> 4 -> 7 -> 8 -> 9
        System.out.println(toString(merge(null, of(5))));                   // 5
    }
}
