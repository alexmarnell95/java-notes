package features.collections.examples;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;

/**
 * PriorityQueue: poll() always returns the smallest element (or the first by a Comparator).
 * offer and poll are O(log n), peek is O(1). Only poll() gives sorted order: printing or looping doesn't.
 */
public final class PriorityQueueExample {

    record Patient(String name, int severity) {            // 10 = most severe
    }

    public static void main(String[] args) {
        PriorityQueue<Integer> minFirst = new PriorityQueue<>(List.of(5, 1, 4));
        System.out.println(minFirst.poll() + " " + minFirst.poll() + " " + minFirst.poll()); // 1 4 5

        PriorityQueue<Patient> queue = new PriorityQueue<>(Comparator.comparingInt(Patient::severity).reversed());
        queue.offer(new Patient("Ann", 3));
        queue.offer(new Patient("Ben", 9));
        queue.offer(new Patient("Cat", 5));
        while (!queue.isEmpty()) {
            System.out.print(queue.poll().name() + " ");   // Ben Cat Ann
        }
        System.out.println();

        System.out.println(longest(List.of("fig", "banana", "kiwi", "clementine", "apple"), 2)); // [clementine, banana]
        System.out.println(highestScorer(Map.of("Ann", 70, "Ben", 95, "Cat", 80)));              // Ben
    }

    /**
     * Top K: the k longest words, longest first, in O(n log k). Keep the best k so far in a queue whose head
     * is the WORST of them (shortest first), so it's the one to throw away when a k+1th arrives.
     */
    static List<String> longest(List<String> words, int k) {
        PriorityQueue<String> best = new PriorityQueue<>(Comparator.comparingInt(String::length));
        for (String word : words) {
            best.offer(word);
            if (best.size() > k) {
                best.poll();                               // drop the shortest
            }
        }
        List<String> result = new ArrayList<>();
        while (!best.isEmpty()) {
            result.add(best.poll());                       // comes out shortest first...
        }
        Collections.reverse(result);                       // ...so turn it round
        return result;
    }

    /** Map entries can go in a queue too: comparingByValue() orders them by value. */
    static String highestScorer(Map<String, Integer> scores) {
        PriorityQueue<Map.Entry<String, Integer>> queue =
                new PriorityQueue<>(Map.Entry.<String, Integer>comparingByValue().reversed());
        queue.addAll(scores.entrySet());
        return queue.poll().getKey();
    }
}
