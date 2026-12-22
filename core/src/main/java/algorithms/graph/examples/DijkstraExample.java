package algorithms.graph.examples;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Deque;
import java.util.List;
import java.util.PriorityQueue;

/**
 * Dijkstra: the shortest distance from one node to all the others, in a graph with weights. O((V + E) log V).
 *
 * Always continue from the CLOSEST node not finished yet: a priority queue finds it quickly. Nothing can improve it later, because
 * any other route starts further away and only gets longer. That's also why it fails with NEGATIVE weights: a longer-looking route
 * could still come out shorter. (Use Bellman-Ford for those.)
 *
 * PriorityQueue can't update an entry, so add a new one instead, and skip the old one when it comes out ("stale").
 * To get the ROUTE, remember the previous node each time a distance improves, then walk back from the end.
 */
public final class DijkstraExample {

    record Edge(int to, int weight) {
    }

    record Visit(int node, int distance) {
    }

    record Result(int[] distances, int[] previous) {
        String routeTo(int target) {
            if (distances[target] == Integer.MAX_VALUE) {
                return "no route";
            }
            Deque<String> route = new ArrayDeque<>();
            for (int node = target; node != -1; node = previous[node]) {
                route.addFirst(String.valueOf(node));
            }
            return String.join(" -> ", route) + " (" + distances[target] + ")";
        }
    }

    static Result shortestPaths(List<List<Edge>> graph, int source) {
        int[] dist = new int[graph.size()];
        int[] previous = new int[graph.size()];
        Arrays.fill(dist, Integer.MAX_VALUE);                   // "not reached yet"
        Arrays.fill(previous, -1);
        dist[source] = 0;
        PriorityQueue<Visit> queue = new PriorityQueue<>(Comparator.comparingInt(Visit::distance));
        queue.offer(new Visit(source, 0));
        while (!queue.isEmpty()) {
            Visit visit = queue.poll();
            if (visit.distance() > dist[visit.node()]) {
                continue;                                       // stale: we've since found a shorter way
            }
            for (Edge e : graph.get(visit.node())) {
                int candidate = visit.distance() + e.weight();
                if (candidate < dist[e.to()]) {
                    dist[e.to()] = candidate;
                    previous[e.to()] = visit.node();
                    queue.offer(new Visit(e.to(), candidate));
                }
            }
        }
        return new Result(dist, previous);
    }

    public static void main(String[] args) {
        List<List<Edge>> graph = List.of(                       // directed: for two-way roads, add each edge twice
                List.of(new Edge(1, 7), new Edge(2, 2)),        // 0 -> 1 (7), 0 -> 2 (2)
                List.of(new Edge(3, 1)),                        // 1 -> 3 (1)
                List.of(new Edge(1, 3), new Edge(3, 8)),        // 2 -> 1 (3), 2 -> 3 (8)
                List.of(),
                List.of(new Edge(0, 1)));                       // 4 -> 0, but nothing leads to 4
        Result result = shortestPaths(graph, 0);
        System.out.println(Arrays.toString(Arrays.copyOf(result.distances(), 4))); // [0, 5, 2, 6]
        System.out.println(result.routeTo(3));                  // 0 -> 2 -> 1 -> 3 (6)
        System.out.println(result.routeTo(4));                  // no route
    }
}
