package algorithms.linkedlist.questions.answers;

/**
 * Q1: Nodes, head and tail.
 *
 * Each NODE holds a value and a reference to the next node. The list only keeps `head` (the first
 * node), `tail` (the last), and `size`.
 *
 *                    MyIntList (linked)          ArrayList
 *   addFirst         O(1)                        O(n) (shift everything right)
 *   addLast          O(1) with a tail pointer     O(1) amortised
 *   get(i)           O(n) (follow i links)        O(1) (array index)
 *   memory           a node object per element    one compact array
 *
 * Remember:
 * - Linked lists win at inserting and removing at the ENDS, or at a node you already hold.
 *   They lose at random access.
 * - In practice ArrayList (or ArrayDeque) is nearly always faster, even for inserts. Arrays are
 *   cache-friendly, while nodes are scattered around the heap, so each `next` may be a cache miss.
 * - Keep a `tail` reference, or addLast becomes O(n).
 */
public final class Q1 {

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

        void addFirst(int value) {
            Node node = new Node(value);
            node.next = head;
            head = node;
            if (tail == null) {
                tail = node;                // the first element is both head and tail
            }
            size++;
        }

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

        int get(int index) {
            if (index < 0 || index >= size) {
                throw new IndexOutOfBoundsException("index " + index + ", size " + size);
            }
            Node current = head;
            for (int i = 0; i < index; i++) {
                current = current.next;
            }
            return current.value;
        }

        @Override
        public String toString() {
            StringBuilder sb = new StringBuilder("[");
            for (Node n = head; n != null; n = n.next) {
                sb.append(n.value).append(n.next != null ? " -> " : "");
            }
            return sb.append("]").toString();
        }
    }

    public static void main(String[] args) {
        MyIntList list = new MyIntList();
        list.addLast(2);
        list.addLast(3);
        list.addFirst(1);
        System.out.println(list + " size " + list.size);   // [1 -> 2 -> 3] size 3
        System.out.println("get(2) = " + list.get(2));      // 3
    }
}
