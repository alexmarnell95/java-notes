package algorithms.graph.examples;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;

/**
 * A graph is VERTICES (nodes) joined by EDGES. Directed: edges are one-way. Weighted: edges have a cost. Path: a route along edges.
 * Cycle: a path back to where it started. Connected: every vertex can reach every other. DAG: directed, with no cycles.
 *
 *                     Memory      Is there an edge A-B?      List A's neighbours
 *   Adjacency matrix  O(V^2)      O(1)                       O(V)
 *   Adjacency list    O(V + E)    O(1) with sets             O(neighbours)
 *
 * Most real graphs are sparse (few edges for each vertex), so use a list. A social network's matrix would be almost all empty.
 *
 * BFS (breadth-first, a queue): nearest first. In an UNWEIGHTED graph, the first time it reaches a node is by a shortest path.
 * DFS (depth-first, recursion or a stack): goes as deep as it can, then backs up. Both are O(V + E). Mark nodes as visited, or a
 * cycle makes them run for ever.
 */
public final class GraphExample {

    private final Map<Integer, Set<Integer>> adjacency = new LinkedHashMap<>(); // keeps insertion order

    void addVertex(int v) {
        adjacency.computeIfAbsent(v, _ -> new LinkedHashSet<>());
    }

    void addEdge(int a, int b) {                                     // undirected: both ways
        addVertex(a);
        addVertex(b);
        adjacency.get(a).add(b);
        adjacency.get(b).add(a);
    }

    Set<Integer> neighbours(int v) {
        return adjacency.getOrDefault(v, Set.of());
    }

    List<Integer> bfs(int start) {
        List<Integer> order = new ArrayList<>();
        Set<Integer> visited = new HashSet<>(List.of(start));
        Queue<Integer> queue = new ArrayDeque<>(List.of(start));
        while (!queue.isEmpty()) {
            int node = queue.poll();
            order.add(node);
            for (int next : neighbours(node)) {
                if (visited.add(next)) {                             // mark when ADDING, or it could be queued twice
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
        for (int next : neighbours(node)) {
            dfs(next, visited, order);
        }
    }

    /** With a stack, the LAST neighbour pushed is visited first, so the order can differ from the recursive one. */
    List<Integer> dfsWithStack(int start) {
        List<Integer> order = new ArrayList<>();
        Set<Integer> visited = new HashSet<>();
        Deque<Integer> stack = new ArrayDeque<>(List.of(start));
        while (!stack.isEmpty()) {
            int node = stack.pop();
            if (visited.add(node)) {                                 // mark when TAKING: it may be on the stack twice
                order.add(node);
                neighbours(node).forEach(stack::push);
            }
        }
        return order;
    }

    /** BFS that remembers how it reached each node, then walks back from the end. Empty if there's no way. */
    List<Integer> shortestPath(int from, int to) {
        Map<Integer, Integer> cameFrom = new HashMap<>();
        cameFrom.put(from, null);                                    // also serves as the visited set
        Queue<Integer> queue = new ArrayDeque<>(List.of(from));
        while (!queue.isEmpty() && !cameFrom.containsKey(to)) {
            int node = queue.poll();
            for (int next : neighbours(node)) {
                if (!cameFrom.containsKey(next)) {
                    cameFrom.put(next, node);
                    queue.offer(next);
                }
            }
        }
        LinkedList<Integer> path = new LinkedList<>();
        if (cameFrom.containsKey(to)) {
            for (Integer node = to; node != null; node = cameFrom.get(node)) {
                path.addFirst(node);                                 // found backwards, so build it from the front
            }
        }
        return path;
    }

    /** Separate groups: start a new search from every node not reached yet. */
    int countGroups() {
        Set<Integer> visited = new HashSet<>();
        int groups = 0;
        for (int v : adjacency.keySet()) {
            if (!visited.contains(v)) {
                groups++;
                dfs(v, visited, new ArrayList<>());                  // marks the whole group
            }
        }
        return groups;
    }

    public static void main(String[] args) {
        GraphExample g = new GraphExample();
        g.addEdge(1, 2);
        g.addEdge(1, 3);
        g.addEdge(2, 4);
        g.addEdge(3, 4);
        g.addEdge(4, 5);
        g.addEdge(8, 9);                                        // not joined to the rest
        g.addVertex(7);                                         // no edges at all

        System.out.println("BFS: " + g.bfs(1));                 // BFS: [1, 2, 3, 4, 5]
        List<Integer> order = new ArrayList<>();
        g.dfs(1, new HashSet<>(), order);
        System.out.println("DFS: " + order);                    // DFS: [1, 2, 4, 3, 5]
        System.out.println("DFS with a stack: " + g.dfsWithStack(1)); // DFS with a stack: [1, 3, 4, 5, 2]
        System.out.println(g.shortestPath(1, 5));               // [1, 2, 4, 5]
        System.out.println(g.shortestPath(1, 9));               // []
        System.out.println(g.countGroups());                    // 3
    }
}
