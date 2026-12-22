package algorithms.graph.examples;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;
import java.util.TreeSet;

/**
 * Topological sort: put the vertices of a directed graph in an order where every edge points forwards. For anything with "this before
 * that": build steps, course requirements, spreadsheet cells. O(V + E).
 *
 * KAHN'S ALGORITHM: count what each item is still waiting for. Take any item waiting for nothing, then take 1 off everything that was
 * waiting for it. Repeat. If you run out of items before all are done, the rest are in a CYCLE, and no order exists.
 */
public final class TopologicalSortExample {

    /** course -> the courses you must take first. */
    static List<String> order(Map<String, List<String>> needs) {
        Map<String, Integer> waitingFor = new LinkedHashMap<>();
        Map<String, List<String>> unlocks = new HashMap<>();              // the same edges, the other way round
        needs.forEach((course, firsts) -> {
            waitingFor.merge(course, firsts.size(), Integer::sum);
            for (String first : firsts) {
                waitingFor.putIfAbsent(first, 0);                         // it may only appear as a requirement
                unlocks.computeIfAbsent(first, _ -> new ArrayList<>()).add(course);
            }
        });

        Queue<String> ready = new ArrayDeque<>();
        waitingFor.forEach((course, count) -> {
            if (count == 0) {
                ready.offer(course);
            }
        });
        List<String> order = new ArrayList<>();
        while (!ready.isEmpty()) {
            String course = ready.poll();
            order.add(course);
            for (String next : unlocks.getOrDefault(course, List.of())) {
                if (waitingFor.merge(next, -1, Integer::sum) == 0) {      // that was the last thing it needed
                    ready.offer(next);
                }
            }
        }
        if (order.size() < waitingFor.size()) {
            Set<String> stuck = new TreeSet<>(waitingFor.keySet());
            stuck.removeAll(order);
            throw new IllegalStateException("going round in circles: " + stuck);
        }
        return order;
    }

    public static void main(String[] args) {
        Map<String, List<String>> courses = new LinkedHashMap<>();
        courses.put("calculus", List.of("algebra"));
        courses.put("physics", List.of("calculus", "algebra"));
        courses.put("rockets", List.of("physics"));
        System.out.println(order(courses));                               // [algebra, calculus, physics, rockets]

        courses.put("algebra", List.of("physics"));
        try {
            order(courses);
        } catch (IllegalStateException e) {
            System.out.println(e.getMessage());                           // going round in circles: [algebra, calculus, physics, rockets]
        }
    }
}
