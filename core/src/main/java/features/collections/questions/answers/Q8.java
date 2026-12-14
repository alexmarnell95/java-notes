package features.collections.questions.answers;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;

/**
 * Q8: PriorityQueue: top K.
 *
 * Top K trick: keep a MIN-heap of size K. Its head is the smallest of the K biggest seen so far. Each new
 * number goes in, and if the heap grows past K, the smallest is removed. Cost: O(n log K) instead of
 * O(n log n) for a full sort, and only K elements of memory.
 *
 * Remember:
 * - PriorityQueue is a binary heap. poll() always returns the SMALLEST element (by natural order or
 *   Comparator). For largest first, use Comparator.reverseOrder().
 * - offer/poll are O(log n), and peek is O(1).
 * - Iterating over a PriorityQueue (or printing it) does NOT give sorted order. Only repeated poll() does.
 */
public final class Q8 {

    static List<Integer> topK(List<Integer> numbers, int k) {
        PriorityQueue<Integer> minHeap = new PriorityQueue<>();
        for (int n : numbers) {
            minHeap.offer(n);
            if (minHeap.size() > k) {
                minHeap.poll();          // drop the smallest
            }
        }
        List<Integer> result = new ArrayList<>(minHeap);
        result.sort(Comparator.reverseOrder());
        return result;
    }

    record Task(String name, int priority) {
    }

    public static void main(String[] args) {
        System.out.println("top 3: " + topK(List.of(5, 1, 9, 3, 7, 2, 8), 3)); // [9, 8, 7]

        PriorityQueue<Task> tasks = new PriorityQueue<>(Comparator.comparingInt(Task::priority));
        tasks.offer(new Task("write docs", 3));
        tasks.offer(new Task("fix outage", 1));
        tasks.offer(new Task("code review", 2));
        while (!tasks.isEmpty()) {
            System.out.println("next: " + tasks.poll().name()); // fix outage, code review, write docs
        }
    }
}
