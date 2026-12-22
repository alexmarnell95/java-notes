package algorithms.heap.examples;

import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.NoSuchElementException;

/**
 * A generic binary heap in an array (min-heap by the given comparator).
 * HEAP PROPERTY: every parent comes before (or equals) its children, so the first is always at the root. The rest is only
 * partly sorted.
 *
 * It's a complete tree (no gaps), so it fits in an array with no node objects:
 *   parent = (i - 1) / 2, children = 2i + 1 and 2i + 2
 *
 *   offer  O(log n)  add at the end, then SIFT UP: swap with the parent while it comes before it
 *   poll   O(log n)  move the last element to the root, then SIFT DOWN: swap with the smaller child
 *   peek   O(1)
 *   build from n values: O(n), by sifting down from the last parent back to the root. Most nodes are near the bottom, and have
 *          hardly anywhere to go. Offering them one by one would be O(n log n).
 */
public final class MinHeap<E> {

    private Object[] heap = new Object[8];
    private int size;
    private final Comparator<? super E> comparator;

    public MinHeap(Comparator<? super E> comparator) {
        this.comparator = comparator;
    }

    /** Heapify: O(n). */
    public MinHeap(Collection<? extends E> values, Comparator<? super E> comparator) {
        this.comparator = comparator;
        heap = Arrays.copyOf(values.toArray(), Math.max(8, values.size()));
        size = values.size();
        for (int i = size / 2 - 1; i >= 0; i--) {         // size / 2 - 1 is the last node with a child
            siftDown(i);
        }
    }

    public void offer(E value) {
        if (size == heap.length) {
            heap = Arrays.copyOf(heap, size * 2);
        }
        heap[size] = value;
        siftUp(size++);
    }

    @SuppressWarnings("unchecked")
    public E poll() {
        if (size == 0) {
            throw new NoSuchElementException();
        }
        E top = (E) heap[0];
        heap[0] = heap[--size];
        heap[size] = null;                                // don't keep the object alive
        siftDown(0);
        return top;
    }

    @SuppressWarnings("unchecked")
    public E peek() {
        return size == 0 ? null : (E) heap[0];
    }

    public boolean isEmpty() {
        return size == 0;
    }

    private void siftUp(int i) {
        while (i > 0 && less(i, (i - 1) / 2)) {
            swap(i, (i - 1) / 2);
            i = (i - 1) / 2;
        }
    }

    private void siftDown(int i) {
        while (true) {
            int child = 2 * i + 1;
            if (child >= size) {
                return;                                   // no children
            }
            if (child + 1 < size && less(child + 1, child)) {
                child++;                                  // pick the smaller child, or it would end up above a smaller one
            }
            if (!less(child, i)) {
                return;                                   // in the right place
            }
            swap(i, child);
            i = child;
        }
    }

    @SuppressWarnings("unchecked")
    private boolean less(int i, int j) {
        return comparator.compare((E) heap[i], (E) heap[j]) < 0;
    }

    private void swap(int i, int j) {
        Object tmp = heap[i];
        heap[i] = heap[j];
        heap[j] = tmp;
    }

    @Override
    public String toString() {
        return Arrays.toString(Arrays.copyOf(heap, size)); // heap order, not sorted order
    }

    public static void main(String[] args) {
        MinHeap<String> heap = new MinHeap<>(Comparator.comparingInt(String::length));
        for (String s : new String[] {"banana", "fig", "apple", "kiwi"}) {
            heap.offer(s);
            System.out.println(heap + ", first: " + heap.peek());
        }
        // [banana], first: banana
        // [fig, banana], first: fig
        // [fig, banana, apple], first: fig
        // [fig, kiwi, apple, banana], first: fig
        while (!heap.isEmpty()) {
            System.out.print(heap.poll() + " ");          // fig kiwi apple banana
        }
        System.out.println();

        MinHeap<Integer> biggestFirst = new MinHeap<>(List.of(3, 8, 5), Comparator.reverseOrder()); // a MAX-heap
        System.out.println(biggestFirst.peek());          // 8
    }
}
