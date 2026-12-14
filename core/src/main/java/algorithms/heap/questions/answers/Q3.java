package algorithms.heap.questions.answers;

import java.util.NoSuchElementException;
import java.util.Random;

/**
 * Q3: Remove the minimum: sift down.
 *
 * The minimum is the root. Removing it leaves a hole, so move the LAST element into the root (the tree
 * stays complete), then SIFT DOWN: swap it with its SMALLER child while that child is smaller. O(log n).
 *
 * Polling everything returns the elements in sorted order. That's heap sort in disguise (Q5).
 *
 * Remember:
 * - Poll = take the root, move the last element to the root, sift down.
 * - Sift down swaps with the SMALLER child (in a min-heap). Swapping with the other one breaks the property.
 */
public final class Q3 {

    static final class IntMinHeap extends Q2.IntMinHeap {
        int poll() {
            if (size == 0) {
                throw new NoSuchElementException();
            }
            int min = heap[0];
            heap[0] = heap[--size];               // last element to the root
            siftDown(0);
            return min;
        }

        private void siftDown(int i) {
            while (true) {
                int left = 2 * i + 1;
                int right = left + 1;
                int smallest = i;
                if (left < size && heap[left] < heap[smallest]) {
                    smallest = left;
                }
                if (right < size && heap[right] < heap[smallest]) {
                    smallest = right;
                }
                if (smallest == i) {
                    return;                         // both children are bigger: done
                }
                swap(i, smallest);
                i = smallest;
            }
        }

        boolean isEmpty() {
            return size == 0;
        }
    }

    public static void main(String[] args) {
        IntMinHeap heap = new IntMinHeap();
        Random random = new Random(7);
        for (int i = 0; i < 10; i++) {
            heap.insert(random.nextInt(100));
        }
        StringBuilder sb = new StringBuilder();
        while (!heap.isEmpty()) {
            sb.append(heap.poll()).append(' ');
        }
        System.out.println(sb.toString().trim());   // ascending order
    }
}
