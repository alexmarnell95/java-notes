package algorithms.heap.questions.answers;

import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;

/**
 * Q4: Generic heap with a Comparator, and O(n) heapify.
 *
 * comparator.compare(a, b) < 0 replaces a < b. A reversed comparator gives a max-heap.
 *
 * HEAPIFY: put all the items into the array, then call siftDown on every PARENT, from the last parent
 * ((n / 2) - 1) back to the root. Each subtree becomes a heap before its parent is processed.
 * It's O(n), not O(n log n), because most nodes are near the BOTTOM and sift down only a little: half
 * the nodes are leaves (0 work), a quarter sift down at most 1 level, an eighth at most 2... The sum
 * n/4 * 1 + n/8 * 2 + n/16 * 3 + ... is below n.
 * (Inserting the n items one at a time costs O(n log n).)
 *
 * Remember:
 * - Build a heap from a collection with heapify: O(n). new PriorityQueue<>(collection) does this.
 * - Max-heap = min-heap with a reversed comparator.
 */
public final class Q4 {

    static final class MyPriorityQueue<E> {
        private Object[] heap;
        private int size;
        private final Comparator<? super E> comparator;

        MyPriorityQueue(Comparator<? super E> comparator) {
            this.comparator = comparator;
            this.heap = new Object[8];
        }

        MyPriorityQueue(Collection<? extends E> items, Comparator<? super E> comparator) {
            this.comparator = comparator;
            this.heap = items.toArray(new Object[Math.max(8, items.size())]);
            this.size = items.size();
            for (int i = size / 2 - 1; i >= 0; i--) {     // heapify: sift down every parent
                siftDown(i);
            }
        }

        void offer(E value) {
            if (size == heap.length) {
                heap = Arrays.copyOf(heap, size * 2);
            }
            heap[size] = value;
            siftUp(size++);
        }

        @SuppressWarnings("unchecked")
        E peek() {
            return size == 0 ? null : (E) heap[0];
        }

        @SuppressWarnings("unchecked")
        E poll() {
            if (size == 0) {
                return null;
            }
            E top = (E) heap[0];
            heap[0] = heap[--size];
            heap[size] = null;
            siftDown(0);
            return top;
        }

        int size() {
            return size;
        }

        @SuppressWarnings("unchecked")
        private boolean less(int i, int j) {
            return comparator.compare((E) heap[i], (E) heap[j]) < 0;
        }

        private void siftUp(int i) {
            while (i > 0 && less(i, (i - 1) / 2)) {
                swap(i, (i - 1) / 2);
                i = (i - 1) / 2;
            }
        }

        private void siftDown(int i) {
            while (true) {
                int left = 2 * i + 1;
                int smallest = i;
                if (left < size && less(left, smallest)) {
                    smallest = left;
                }
                if (left + 1 < size && less(left + 1, smallest)) {
                    smallest = left + 1;
                }
                if (smallest == i) {
                    return;
                }
                swap(i, smallest);
                i = smallest;
            }
        }

        private void swap(int i, int j) {
            Object tmp = heap[i];
            heap[i] = heap[j];
            heap[j] = tmp;
        }
    }

    record Task(String name, int priority) {
    }

    public static void main(String[] args) {
        MyPriorityQueue<Task> tasks = new MyPriorityQueue<>(List.of(
                new Task("email", 3), new Task("outage", 1), new Task("lunch", 5), new Task("review", 2)),
                Comparator.comparingInt(Task::priority));
        tasks.offer(new Task("deploy", 2));
        while (tasks.size() > 0) {
            System.out.print(tasks.poll().name() + " ");     // outage deploy review email lunch (deploy and review tie on 2: a heap is not stable)
        }
        System.out.println();

        MyPriorityQueue<Integer> maxHeap = new MyPriorityQueue<>(List.of(4, 9, 1, 7), Comparator.reverseOrder());
        System.out.println("max-heap peek: " + maxHeap.peek());   // 9
    }
}
