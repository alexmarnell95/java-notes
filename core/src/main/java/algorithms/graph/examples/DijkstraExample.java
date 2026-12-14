package algorithms.graph.examples;

import java.util.Arrays;
import java.util.List;
import java.util.PriorityQueue;

/**
 * Dijkstra on an int-indexed weighted graph: shortest distance from a source to every node. O((V + E) log V).
 */
public final class DijkstraExample {

    record Edge(int to, int weight) {
    }

    static int[] shortestDistances(List<List<Edge>> graph, int source) {
        int[] dist = new int[graph.size()];
        Arrays.fill(dist, Integer.MAX_VALUE);
        dist[source] = 0;
        PriorityQueue<int[]> queue = new PriorityQueue<>((a, b) -> Integer.compare(a[1], b[1])); // {node, distance}
        queue.offer(new int[] {source, 0});
        while (!queue.isEmpty()) {
            int[] top = queue.poll();
            int node = top[0];
            if (top[1] > dist[node]) {
                continue;                                       // stale
            }
            for (Edge e : graph.get(node)) {
                int candidate = dist[node] + e.weight();
                if (candidate < dist[e.to()]) {
                    dist[e.to()] = candidate;
                    queue.offer(new int[] {e.to(), candidate});
                }
            }
        }
        return dist;
    }

    public static void main(String[] args) {
        List<List<Edge>> graph = List.of(
                List.of(new Edge(1, 4), new Edge(2, 1)),        // 0 -> 1 (4), 0 -> 2 (1)
                List.of(new Edge(3, 1)),                        // 1 -> 3 (1)
                List.of(new Edge(1, 2), new Edge(3, 5)),        // 2 -> 1 (2), 2 -> 3 (5)
                List.of());
        System.out.println(Arrays.toString(shortestDistances(graph, 0)));   // [0, 3, 1, 4]
    }
}
