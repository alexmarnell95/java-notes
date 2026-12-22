package algorithms.linkedlist.examples;

/**
 * Working directly with nodes. Draw the boxes and arrows first, and never overwrite a `next` you still need: save it.
 *
 *   REVERSE         walk along, turning each arrow round
 *   SLOW AND FAST   fast moves 2 steps for slow's 1. When fast reaches the end, slow is in the middle. If there's a
 *                   cycle, fast goes round and catches slow. O(1) memory
 *   DUMMY HEAD      a fake first node, so the first real one isn't a special case. The answer is dummy.next
 */
public final class ListPointersExample {

    static final class Node {
        final char value;
        Node next;

        Node(char value, Node next) {
            this.value = value;
            this.next = next;
        }
    }

    static Node of(String letters) {
        Node head = null;
        for (int i = letters.length() - 1; i >= 0; i--) {   // backwards, so each new node goes on the front
            head = new Node(letters.charAt(i), head);
        }
        return head;
    }

    static String show(Node head) {
        StringBuilder sb = new StringBuilder();
        for (Node n = head; n != null; n = n.next) {
            sb.append(n.value);
        }
        return sb.toString();
    }

    static Node reverse(Node head) {
        Node previous = null;
        Node current = head;
        while (current != null) {
            Node next = current.next;                       // 1. save what comes next
            current.next = previous;                        // 2. turn the arrow round
            previous = current;                             // 3. move both along
            current = next;
        }
        return previous;                                    // the old last node
    }

    /** Recursive: reverse everything after head, then put head on the end. O(n) stack space. */
    static Node reverseRecursive(Node head) {
        if (head == null || head.next == null) {
            return head;
        }
        Node newHead = reverseRecursive(head.next);
        head.next.next = head;                              // the node after me now points back at me
        head.next = null;                                   // and I'm the end, for now
        return newHead;
    }

    /** For an even count, this gives the second of the two middles. */
    static Node middle(Node head) {
        Node slow = head;
        Node fast = head;
        while (fast != null && fast.next != null) {         // check both: fast is about to take two steps
            slow = slow.next;
            fast = fast.next.next;
        }
        return slow;
    }

    static boolean hasCycle(Node head) {
        Node slow = head;
        Node fast = head;
        while (fast != null && fast.next != null) {
            slow = slow.next;
            fast = fast.next.next;
            if (slow == fast) {                             // the same NODE, not just an equal value
                return true;
            }
        }
        return false;                                       // fast fell off the end
    }

    /** Joins two sorted lists by re-linking their nodes: no new nodes, except the dummy. */
    static Node merge(Node a, Node b) {
        Node dummy = new Node('?', null);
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
        tail.next = a != null ? a : b;                      // the rest is already linked and sorted
        return dummy.next;
    }

    public static void main(String[] args) {
        System.out.println(show(reverse(of("abcd"))));               // dcba
        System.out.println(show(reverseRecursive(of("abcd"))));      // dcba
        System.out.println(reverse(null));                           // null
        System.out.println(middle(of("abc")).value + " " + middle(of("abcd")).value); // b c
        System.out.println(show(merge(of("ace"), of("bdfg"))));      // abcdefg
        System.out.println(show(merge(null, of("xy"))));             // xy

        Node loop = of("abc");
        System.out.println(hasCycle(loop));                          // false
        loop.next.next.next = loop.next;                             // c -> b
        System.out.println(hasCycle(loop));                          // true
    }
}
