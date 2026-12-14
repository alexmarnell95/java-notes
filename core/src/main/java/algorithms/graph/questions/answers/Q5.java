package algorithms.graph.questions.answers;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Queue;

/**
 * Q5: Topological sort and cycle detection.
 *
 * TOPOLOGICAL ORDER: an ordering of a DIRECTED graph where every edge points forwards, so every task
 * comes after everything it depends on. It only exists if there are no cycles (a DAG).
 *
 * KAHN'S ALGORITHM (a BFS):
 *  1. Count each node's IN-DEGREE (how many prerequisites it has).
 *  2. Queue every node with in-degree 0: it's ready to run.
 *  3. Take a node, add it to the order, and decrement the in-degree of everything that depends on it.
 *     Any that reach 0 become ready.
 *  4. If the order ends up shorter than the number of nodes, the rest are stuck waiting on each other:
 *     a CYCLE.
 *
 * Remember:
 * - Dependencies -> directed edges (prerequisite -> dependent) -> topological sort.
 *   Used by Gradle tasks, Maven modules, Spring bean creation, spreadsheet formulas, course planning.
 * - Order shorter than the node count = there's a cycle. (Spring reports these as circular references,
 *   reflection Q8.)
 */
public final class Q5 {

    /** dependencies: task -> the tasks it needs first. Returns a build order, or throws if there's a cycle. */
    static List<String> buildOrder(Map<String, List<String>> dependencies) {
        Map<String, Integer> inDegree = new LinkedHashMap<>();
        Map<String, List<String>> dependents = new LinkedHashMap<>();   // edge: prerequisite -> dependent
        dependencies.forEach((task, needs) -> {
            inDegree.merge(task, needs.size(), Integer::sum);
            for (String need : needs) {
                inDegree.putIfAbsent(need, 0);
                dependents.computeIfAbsent(need, _ -> new ArrayList<>()).add(task);
            }
        });

        Queue<String> ready = new ArrayDeque<>();
        inDegree.forEach((task, degree) -> {
            if (degree == 0) {
                ready.offer(task);
            }
        });

        List<String> order = new ArrayList<>();
        while (!ready.isEmpty()) {
            String task = ready.poll();
            order.add(task);
            for (String next : dependents.getOrDefault(task, List.of())) {
                if (inDegree.merge(next, -1, Integer::sum) == 0) {
                    ready.offer(next);
                }
            }
        }
        if (order.size() < inDegree.size()) {
            List<String> stuck = new ArrayList<>(inDegree.keySet());
            stuck.removeAll(order);
            throw new IllegalStateException("cycle among " + stuck);
        }
        return order;
    }

    public static void main(String[] args) {
        Map<String, List<String>> build = new LinkedHashMap<>();
        build.put("compile", List.of("download"));
        build.put("test", List.of("compile"));
        build.put("javadoc", List.of("compile"));
        build.put("package", List.of("test", "javadoc"));
        build.put("publish", List.of("package"));
        System.out.println(buildOrder(build));   // [download, compile, test, javadoc, package, publish]

        Map<String, List<String>> cyclic = new LinkedHashMap<>(build);
        cyclic.put("download", List.of("publish"));    // download now needs publish: a cycle
        try {
            buildOrder(cyclic);
        } catch (IllegalStateException e) {
            System.out.println(e.getMessage());
        }
    }
}
