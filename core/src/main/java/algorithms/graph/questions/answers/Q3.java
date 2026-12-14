package algorithms.graph.questions.answers;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;

/**
 * Q3: Breadth-first search and shortest paths.
 *
 * BFS explores in RINGS: first the start, then everything 1 edge away, then 2 edges away... A QUEUE
 * makes that happen: nodes are processed in the order they were discovered. Mark nodes as visited when
 * they're ENQUEUED, so none is queued twice.
 *
 * Shortest path: because BFS reaches every node at distance d before any node at distance d + 1, the
 * FIRST time it reaches a node is along a shortest path (counting edges). Record each node's PARENT
 * (the node it was discovered from), then walk back from the target to rebuild the path.
 *
 * Remember:
 * - BFS = queue + visited set. O(V + E).
 * - BFS gives shortest paths in UNWEIGHTED graphs only. With weights, use Dijkstra (Q7).
 * - Mark visited when ENQUEUING, not when dequeuing, or nodes get queued several times.
 */
public final class Q3 {

    static <T> List<T> bfsOrder(Q2.Graph<T> g, T start) {
        List<T> order = new ArrayList<>();
        Set<T> visited = new LinkedHashSet<>();
        Queue<T> queue = new ArrayDeque<>();
        queue.offer(start);
        visited.add(start);
        while (!queue.isEmpty()) {
            T node = queue.poll();
            order.add(node);
            for (T next : g.neighbours(node)) {
                if (visited.add(next)) {         // add returns false if already visited
                    queue.offer(next);
                }
            }
        }
        return order;
    }

    static <T> List<T> shortestPath(Q2.Graph<T> g, T from, T to) {
        Map<T, T> parent = new HashMap<>();
        Queue<T> queue = new ArrayDeque<>();
        queue.offer(from);
        parent.put(from, from);
        while (!queue.isEmpty()) {
            T node = queue.poll();
            if (node.equals(to)) {
                List<T> path = new ArrayList<>();
                for (T at = to; !at.equals(from); at = parent.get(at)) {
                    path.add(at);
                }
                path.add(from);
                return path.reversed();
            }
            for (T next : g.neighbours(node)) {
                if (!parent.containsKey(next)) {
                    parent.put(next, node);
                    queue.offer(next);
                }
            }
        }
        return List.of();                         // unreachable
    }

    public static void main(String[] args) {
        Q2.Graph<String> g = Q2.friendships();
        System.out.println("BFS from Alice: " + bfsOrder(g, "Alice"));         // [Alice, Bob, Carol, Dave, Eve]
        System.out.println("Alice to Eve:   " + shortestPath(g, "Alice", "Eve"));  // [Alice, Bob, Dave, Eve]
        System.out.println("Alice to Frank: " + shortestPath(g, "Alice", "Frank")); // []
    }
}
