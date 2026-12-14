package features.collections.examples;

import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;

/**
 * PriorityQueue: poll() always returns the smallest element (or the first by a Comparator).
 */
public final class PriorityQueueExample {

    public static void main(String[] args) {
        PriorityQueue<Integer> minFirst = new PriorityQueue<>();
        minFirst.addAll(List.of(5, 1, 4));
        System.out.println(minFirst.poll() + " " + minFirst.poll() + " " + minFirst.poll()); // 1 4 5

        PriorityQueue<String> longestFirst = new PriorityQueue<>(Comparator.comparingInt(String::length).reversed());
        longestFirst.addAll(List.of("fig", "banana", "apple"));
        System.out.println(longestFirst.poll());   // banana
    }
}
