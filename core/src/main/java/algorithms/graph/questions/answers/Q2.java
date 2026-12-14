package algorithms.graph.questions.answers;

import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

/**
 * Q2: An adjacency-list graph.
 *
 * Map<T, Set<T>>: each vertex maps to the set of its neighbours. Undirected means every edge is added
 * BOTH ways. A Set ignores duplicate edges and makes "is there an edge?" O(1).
 * The Linked versions keep insertion order, which makes the output of later questions predictable.
 *
 * Remember:
 * - Undirected edge = add it in both directions. Directed = one direction only.
 * - computeIfAbsent(v, k -> new LinkedHashSet<>()) creates a vertex the first time it's seen.
 */
public final class Q2 {

    static final class Graph<T> {
        private final Map<T, Set<T>> adjacency = new LinkedHashMap<>();

        void addVertex(T v) {
            adjacency.computeIfAbsent(v, _ -> new LinkedHashSet<>());
        }

        void addEdge(T a, T b) {
            addVertex(a);
            addVertex(b);
            adjacency.get(a).add(b);
            adjacency.get(b).add(a);              // undirected: both ways
        }

        Set<T> neighbours(T v) {
            return adjacency.getOrDefault(v, Set.of());
        }

        Set<T> vertices() {
            return adjacency.keySet();
        }
    }

    static Graph<String> friendships() {
        Graph<String> g = new Graph<>();
        g.addEdge("Alice", "Bob");
        g.addEdge("Alice", "Carol");
        g.addEdge("Bob", "Dave");
        g.addEdge("Carol", "Dave");
        g.addEdge("Dave", "Eve");
        g.addEdge("Frank", "Grace");             // a separate group
        g.addVertex("Heidi");                    // no friends yet
        return g;
    }

    public static void main(String[] args) {
        Graph<String> g = friendships();
        for (String person : g.vertices()) {
            System.out.println(person + " -> " + g.neighbours(person));
        }
    }
}
