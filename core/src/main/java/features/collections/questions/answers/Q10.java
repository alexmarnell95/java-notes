package features.collections.questions.answers;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

/**
 * Q10: Putting it together: order report.
 *
 * Remember:
 * - computeIfAbsent(key, k -> new TreeSet<>()).add(value) is the standard "map of collections" idiom.
 *   It creates the inner collection the first time a key is seen.
 * - Pick each collection for what you need from it: TreeMap/TreeSet for sorted output, HashMap for fast
 *   counting, and a PriorityQueue for top-K.
 */
public final class Q10 {

    record Order(String customer, String title) {
    }

    public static void main(String[] args) {
        List<Order> orders = List.of(
                new Order("carol", "Dune"),
                new Order("alice", "Neuromancer"),
                new Order("alice", "Dune"),
                new Order("bob", "Dune"),
                new Order("bob", "Foundation"),
                new Order("alice", "Foundation"),
                new Order("carol", "Dune"));

        // 1. customer -> sorted titles, customers sorted
        Map<String, Set<String>> titlesByCustomer = new TreeMap<>();
        for (Order order : orders) {
            titlesByCustomer.computeIfAbsent(order.customer(), c -> new TreeSet<>()).add(order.title());
        }
        System.out.println("by customer: " + titlesByCustomer);

        // 2. title -> number of orders
        Map<String, Integer> ordersPerTitle = new HashMap<>();
        for (Order order : orders) {
            ordersPerTitle.merge(order.title(), 1, Integer::sum);
        }
        System.out.println("per title:   " + ordersPerTitle);

        // 3. top 2 titles: a min-heap of size 2, ordered by count (Q8)
        PriorityQueue<Map.Entry<String, Integer>> top = new PriorityQueue<>(Map.Entry.comparingByValue());
        for (Map.Entry<String, Integer> entry : ordersPerTitle.entrySet()) {
            top.offer(entry);
            if (top.size() > 2) {
                top.poll();
            }
        }
        List<String> best = new ArrayList<>();
        while (!top.isEmpty()) {
            best.add(0, top.poll().getKey()); // smallest comes out first, so insert at the front
        }
        System.out.println("top 2:       " + best); // [Dune, Foundation]
    }
}
