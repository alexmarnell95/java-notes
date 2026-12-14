package algorithms.graph.questions.answers;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.TreeMap;

/**
 * Q7: Dijkstra's shortest path.
 *
 * Keep the best known distance to every city (initially infinite, and 0 for the start). Repeatedly take
 * the UNSETTLED city with the SMALLEST known distance. That distance is now final. Then "relax" its
 * edges: if going through it gives a neighbour a shorter distance, update the neighbour and remember it
 * came from here.
 *
 * PRIORITY QUEUE: "the unsettled city with the smallest distance" is exactly what a min-heap gives in
 * O(log V). Scanning all cities each time would be O(V^2). Total: O((V + E) log V).
 * (Java's PriorityQueue can't decrease a key, so push a new entry and skip stale ones when they come
 * out. That's the standard trick.)
 *
 * Negative weights: Dijkstra assumes that once a city is settled, no later path can be shorter. That's
 * true because adding edges can only add distance. A negative edge breaks this, since a longer-looking
 * path could get cheaper later. Use Bellman-Ford for negative weights.
 *
 * Remember:
 * - Weighted shortest paths with non-negative weights = Dijkstra + a min-heap.
 * - Store `previous` for each node to rebuild the route, just like BFS's parent map.
 * - Skip queue entries whose distance is worse than the best known one (they're stale).
 */
public final class Q7 {

    record Edge(String to, int minutes) {
    }

    record Entry(String city, int distance) {
    }

    static Map<String, List<Edge>> roads() {
        Map<String, List<Edge>> g = new HashMap<>();
        String[][] data = {
                {"A", "B", "4"}, {"A", "C", "1"}, {"C", "B", "2"}, {"B", "D", "1"},
                {"C", "D", "5"}, {"D", "E", "3"}};
        for (String[] r : data) {                                   // undirected roads
            int minutes = Integer.parseInt(r[2]);
            g.computeIfAbsent(r[0], _ -> new ArrayList<>()).add(new Edge(r[1], minutes));
            g.computeIfAbsent(r[1], _ -> new ArrayList<>()).add(new Edge(r[0], minutes));
        }
        return g;
    }

    public static void main(String[] args) {
        Map<String, List<Edge>> graph = roads();
        Map<String, Integer> distance = new TreeMap<>();
        Map<String, String> previous = new HashMap<>();
        PriorityQueue<Entry> queue = new PriorityQueue<>((x, y) -> Integer.compare(x.distance(), y.distance()));

        distance.put("A", 0);
        queue.offer(new Entry("A", 0));
        while (!queue.isEmpty()) {
            Entry current = queue.poll();
            if (current.distance() > distance.get(current.city())) {
                continue;                                         // stale entry
            }
            for (Edge e : graph.getOrDefault(current.city(), List.of())) {
                int candidate = current.distance() + e.minutes();
                if (candidate < distance.getOrDefault(e.to(), Integer.MAX_VALUE)) {
                    distance.put(e.to(), candidate);              // relax
                    previous.put(e.to(), current.city());
                    queue.offer(new Entry(e.to(), candidate));
                }
            }
        }
        System.out.println("fastest from A: " + distance);       // {A=0, B=3, C=1, D=4, E=7}

        List<String> route = new ArrayList<>();
        for (String at = "E"; at != null; at = previous.get(at)) {
            route.addFirst(at);
        }
        System.out.println("route A -> E: " + String.join(" -> ", route) + " (" + distance.get("E") + " min)"); // A -> C -> B -> D -> E (7 min)
    }
}
