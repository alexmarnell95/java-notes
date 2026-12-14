package algorithms.heap.examples;

import java.util.Arrays;
import java.util.Comparator;
import java.util.NoSuchElementException;

/**
 * A generic binary heap in an array (min-heap by the given comparator).
 * offer/poll O(log n), peek O(1). parent = (i-1)/2, children = 2i+1, 2i+2.
 */
public final class MinHeap<E> {

    private Object[] heap = new Object[8];
    private int size;
    private final Comparator<? super E> comparator;

    public MinHeap(Comparator<? super E> comparator) {
        this.comparator = comparator;
    }

    public void offer(E value) {
        if (size == heap.length) {
            heap = Arrays.copyOf(heap, size * 2);
        }
        heap[size] = value;
        int i = size++;
        while (i > 0 && less(i, (i - 1) / 2)) {          // sift up
            swap(i, (i - 1) / 2);
            i = (i - 1) / 2;
        }
    }

    @SuppressWarnings("unchecked")
    public E poll() {
        if (size == 0) {
            throw new NoSuchElementException();
        }
        E top = (E) heap[0];
        heap[0] = heap[--size];
        heap[size] = null;
        int i = 0;
        while (true) {                                    // sift down
            int child = 2 * i + 1;
            if (child >= size) {
                break;
            }
            if (child + 1 < size && less(child + 1, child)) {
                child++;                                  // pick the smaller child
            }
            if (!less(child, i)) {
                break;
            }
            swap(i, child);
            i = child;
        }
        return top;
    }

    @SuppressWarnings("unchecked")
    public E peek() {
        return size == 0 ? null : (E) heap[0];
    }

    public boolean isEmpty() {
        return size == 0;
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

    public static void main(String[] args) {
        MinHeap<String> heap = new MinHeap<>(Comparator.comparingInt(String::length));
        for (String s : new String[] {"banana", "fig", "apple", "kiwi"}) {
            heap.offer(s);
        }
        while (!heap.isEmpty()) {
            System.out.print(heap.poll() + " ");          // fig kiwi apple banana
        }
        System.out.println();
    }
}
