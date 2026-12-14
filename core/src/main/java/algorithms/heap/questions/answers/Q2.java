package algorithms.heap.questions.answers;

import java.util.Arrays;
import java.util.NoSuchElementException;

/**
 * Q2: Insert: sift up.
 *
 * Put the new value at the END of the array (the next free spot keeps the tree complete). It may be
 * smaller than its parent, which breaks the heap property, so SIFT UP: swap with the parent while it's
 * smaller. At most one swap per level: O(log n).
 *
 * Remember:
 * - Insert = add at the end + sift up. Only the path from the new leaf to the root can be affected.
 */
public final class Q2 {

    static class IntMinHeap {
        int[] heap = new int[4];
        int size;

        void insert(int value) {
            if (size == heap.length) {
                heap = Arrays.copyOf(heap, size * 2);
            }
            heap[size] = value;
            siftUp(size);
            size++;
        }

        private void siftUp(int i) {
            while (i > 0) {
                int parent = (i - 1) / 2;
                if (heap[i] >= heap[parent]) {
                    break;                         // heap property holds
                }
                swap(i, parent);
                i = parent;
            }
        }

        int peek() {
            if (size == 0) {
                throw new NoSuchElementException();
            }
            return heap[0];
        }

        void swap(int i, int j) {
            int tmp = heap[i];
            heap[i] = heap[j];
            heap[j] = tmp;
        }

        @Override
        public String toString() {
            return Arrays.toString(Arrays.copyOf(heap, size));
        }
    }

    public static void main(String[] args) {
        IntMinHeap heap = new IntMinHeap();
        for (int v : new int[] {5, 7, 3, 9, 1}) {
            heap.insert(v);
            System.out.println("insert " + v + " -> " + heap + "  min " + heap.peek());
        }
        // insert 1 -> [1, 3, 5, 9, 7]  min 1
    }
}
