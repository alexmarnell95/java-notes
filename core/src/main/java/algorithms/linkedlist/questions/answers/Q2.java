package algorithms.linkedlist.questions.answers;

import java.util.NoSuchElementException;

/**
 * Q2: Removing elements.
 *
 * To remove a node, make the PREVIOUS node's `next` skip over it. That's why removal walks with a
 * `previous` pointer. The head has no previous node, so it's a special case. If the removed node was
 * the tail, the tail moves back to `previous`. If the list becomes empty, both head and tail must become null.
 *
 * Remember:
 * - Edge cases to always test: empty list, one element, the head, the tail, and a value not present.
 * - Forgetting to update `tail` is the classic bug: the next addLast then attaches to a removed node.
 * - A "dummy" node before the head removes the head special case (see Q6 and Q7).
 */
public final class Q2 {

    static final class Node {
        int value;
        Node next;

        Node(int value) {
            this.value = value;
        }
    }

    static final class MyIntList {
        Node head;
        Node tail;
        int size;

        void addLast(int value) {
            Node node = new Node(value);
            if (tail == null) {
                head = node;
            } else {
                tail.next = node;
            }
            tail = node;
            size++;
        }

        int removeFirst() {
            if (head == null) {
                throw new NoSuchElementException("empty list");
            }
            int value = head.value;
            head = head.next;
            if (head == null) {
                tail = null;                 // it was the only element
            }
            size--;
            return value;
        }

        boolean remove(int value) {
            Node previous = null;
            for (Node current = head; current != null; previous = current, current = current.next) {
                if (current.value == value) {
                    if (previous == null) {
                        head = current.next;           // removing the head
                    } else {
                        previous.next = current.next;  // skip over it
                    }
                    if (current == tail) {
                        tail = previous;               // removing the tail
                    }
                    size--;
                    return true;
                }
            }
            return false;
        }

        @Override
        public String toString() {
            StringBuilder sb = new StringBuilder("[");
            for (Node n = head; n != null; n = n.next) {
                sb.append(n.value).append(n.next != null ? ", " : "");
            }
            return sb.append("] head=" + (head == null ? null : head.value) + " tail=" + (tail == null ? null : tail.value)).toString();
        }
    }

    public static void main(String[] args) {
        MyIntList list = new MyIntList();
        for (int i = 1; i <= 4; i++) {
            list.addLast(i);
        }
        list.remove(1);                          // head
        System.out.println(list);                // [2, 3, 4] head=2 tail=4
        list.remove(4);                          // tail
        System.out.println(list);                // [2, 3] head=2 tail=3
        System.out.println(list.remove(99));     // false
        list.removeFirst();
        list.removeFirst();
        System.out.println(list);                // [] head=null tail=null
        list.addLast(7);                         // still works after emptying
        System.out.println(list);                // [7] head=7 tail=7
    }
}
