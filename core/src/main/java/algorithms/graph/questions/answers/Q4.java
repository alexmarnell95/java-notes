package algorithms.graph.questions.answers;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Q4: Depth-first search and connected components.
 *
 * DFS goes as DEEP as possible along one path before backing up and trying another. Recursion gives the
 * backtracking for free (the call stack). The iterative version uses an explicit STACK instead. That
 * avoids StackOverflowError on very deep graphs, but visits neighbours in a slightly different order.
 *
 * CONNECTED COMPONENTS: loop over every vertex. Each time you find an unvisited one, start a new
 * component and DFS from it, marking everything reachable. The number of DFS starts is the number of
 * components. O(V + E).
 *
 * Remember:
 * - DFS = recursion (or a stack) + visited set. BFS = queue + visited set. Both are O(V + E).
 * - DFS: components, cycle detection, topological order, mazes and backtracking.
 *   BFS: shortest paths, and "levels" or "degrees of separation".
 */
public final class Q4 {

    static <T> void dfsRecursive(Q2.Graph<T> g, T node, Set<T> visited, List<T> order) {
        if (!visited.add(node)) {
            return;
        }
        order.add(node);
        for (T next : g.neighbours(node)) {
            dfsRecursive(g, next, visited, order);
        }
    }

    static <T> List<T> dfsIterative(Q2.Graph<T> g, T start) {
        List<T> order = new ArrayList<>();
        Set<T> visited = new HashSet<>();
        Deque<T> stack = new ArrayDeque<>();
        stack.push(start);
        while (!stack.isEmpty()) {
            T node = stack.pop();
            if (!visited.add(node)) {
                continue;
            }
            order.add(node);
            for (T next : new ArrayList<>(g.neighbours(node)).reversed()) {   // reversed so the first neighbour is popped first
                if (!visited.contains(next)) {
                    stack.push(next);
                }
            }
        }
        return order;
    }

    static <T> List<List<T>> components(Q2.Graph<T> g) {
        List<List<T>> components = new ArrayList<>();
        Set<T> visited = new HashSet<>();
        for (T v : g.vertices()) {
            if (!visited.contains(v)) {
                List<T> component = new ArrayList<>();
                dfsRecursive(g, v, visited, component);
                components.add(component);
            }
        }
        return components;
    }

    public static void main(String[] args) {
        Q2.Graph<String> g = Q2.friendships();
        List<String> order = new ArrayList<>();
        dfsRecursive(g, "Alice", new HashSet<>(), order);
        System.out.println("DFS recursive: " + order);                   // [Alice, Bob, Dave, Carol, Eve]
        System.out.println("DFS iterative: " + dfsIterative(g, "Alice")); // [Alice, Bob, Dave, Carol, Eve]
        List<List<String>> groups = components(g);
        System.out.println(groups.size() + " friend groups: " + groups);
        // 3 friend groups: [[Alice, Bob, Dave, Carol, Eve], [Frank, Grace], [Heidi]]
    }
}
