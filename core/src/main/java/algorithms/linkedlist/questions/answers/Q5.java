package algorithms.linkedlist.questions.answers;

/**
 * Q5: Slow and fast pointers: middle node and cycle detection.
 *
 * MIDDLE: `slow` moves 1 step and `fast` moves 2. When fast reaches the end, slow is halfway. One pass,
 * no size needed.
 *
 * CYCLE (Floyd's "tortoise and hare"): with no cycle, fast reaches null. With a cycle, both pointers end
 * up going round the loop, and fast gains one step per move, so it MUST eventually land on slow.
 * O(n) time, O(1) memory. (A HashSet of visited nodes also works, but needs O(n) memory.)
 *
 * Remember:
 * - Slow/fast pointers: middle of a list, cycle detection, and "the k-th node from the end" (start
 *   fast k steps ahead).
 * - Check `fast != null && fast.next != null` before each double step.
 */
public final class Q5 {

    static final class Node {
        final int value;
        Node next;

        Node(int value) {
            this.value = value;
        }
    }

    static Node build(int count) {
        Node head = new Node(1);
        Node current = head;
        for (int i = 2; i <= count; i++) {
            current.next = new Node(i);
            current = current.next;
        }
        return head;
    }

    static Node middle(Node head) {
        Node slow = head;
        Node fast = head;
        while (fast != null && fast.next != null) {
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
            if (slow == fast) {
                return true;              // fast caught up from behind: there's a loop
            }
        }
        return false;                     // fast fell off the end
    }

    public static void main(String[] args) {
        System.out.println("middle of 1..5: " + middle(build(5)).value);   // 3
        System.out.println("middle of 1..6: " + middle(build(6)).value);   // 4 (the second middle)

        Node list = build(6);
        System.out.println("cycle? " + hasCycle(list));                    // false
        Node last = list;
        while (last.next != null) {
            last = last.next;
        }
        last.next = list.next.next;                                        // 6 -> 3: a loop
        System.out.println("cycle? " + hasCycle(list));                    // true
    }
}
