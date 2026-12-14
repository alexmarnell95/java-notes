package algorithms.heap.questions.answers;

/**
 * Q1: What a binary heap is.
 *
 * A COMPLETE binary tree (every level is full except perhaps the last, which fills from the left) with
 * the HEAP PROPERTY. In a MIN-heap, every parent is <= its children, so the minimum is always the root.
 * It's only partly ordered: siblings and cousins can be in any order. That's all a priority queue needs.
 *
 * ARRAY storage: a complete tree has no gaps, so it packs into an array level by level, with no node
 * objects or pointers, cache-friendly:
 *   index:   0  1  2  3  4  5
 *   value:  [1, 3, 2, 7, 4, 5]          1
 *                                     /   \
 *                                    3     2
 *                                   / \   /
 *                                  7   4 5
 *   parent(i) = (i - 1) / 2    left(i) = 2i + 1    right(i) = 2i + 2
 *
 * peek O(1) (the root). insert O(log n) (sift up). poll O(log n) (sift down). The height is log n
 * because the tree is complete. Building from n items: O(n) (Q4).
 *
 * Remember:
 * - Heap = complete binary tree in an array + parent <= children. The min is at index 0.
 * - It's not sorted. Only the root is guaranteed to be the smallest.
 * - java.util.PriorityQueue is a binary min-heap. Its iterator does NOT return elements in priority order.
 */
public final class Q1 {

    public static void main(String[] args) {
        int[] heap = {1, 3, 2, 7, 4, 5};
        for (int i = 0; i < heap.length; i++) {
            int left = 2 * i + 1;
            int right = 2 * i + 2;
            System.out.printf("index %d value %d  parent %s  children %s %s%n", i, heap[i],
                    i == 0 ? "-" : String.valueOf(heap[(i - 1) / 2]),
                    left < heap.length ? heap[left] : "-", right < heap.length ? heap[right] : "-");
        }
    }
}
