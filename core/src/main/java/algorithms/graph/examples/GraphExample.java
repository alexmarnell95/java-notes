package algorithms.graph.examples;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;

/**
 * An adjacency-list graph with BFS (queue) and DFS (recursion). Both O(V + E).
 */
public final class GraphExample {

    private final Map<Integer, List<Integer>> adjacency = new LinkedHashMap<>();

    void addEdge(int a, int b) {                                     // undirected
        adjacency.computeIfAbsent(a, _ -> new ArrayList<>()).add(b);
        adjacency.computeIfAbsent(b, _ -> new ArrayList<>()).add(a);
    }

    List<Integer> bfs(int start) {
        List<Integer> order = new ArrayList<>();
        Set<Integer> visited = new HashSet<>(List.of(start));
        Queue<Integer> queue = new ArrayDeque<>(List.of(start));
        while (!queue.isEmpty()) {
            int node = queue.poll();
            order.add(node);
            for (int next : adjacency.getOrDefault(node, List.of())) {
                if (visited.add(next)) {
                    queue.offer(next);
                }
            }
        }
        return order;
    }

    void dfs(int node, Set<Integer> visited, List<Integer> order) {
        if (!visited.add(node)) {
            return;
        }
        order.add(node);
        for (int next : adjacency.getOrDefault(node, List.of())) {
            dfs(next, visited, order);
        }
    }

    public static void main(String[] args) {
        GraphExample g = new GraphExample();
        g.addEdge(1, 2);
        g.addEdge(1, 3);
        g.addEdge(2, 4);
        g.addEdge(3, 4);
        g.addEdge(4, 5);
        System.out.println("BFS: " + g.bfs(1));                 // [1, 2, 3, 4, 5]
        List<Integer> order = new ArrayList<>();
        g.dfs(1, new HashSet<>(), order);
        System.out.println("DFS: " + order);                    // [1, 2, 4, 3, 5]
    }
}
