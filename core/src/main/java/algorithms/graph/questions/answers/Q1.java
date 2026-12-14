package algorithms.graph.questions.answers;

/**
 * Q1: Graph vocabulary and representations.
 *
 * VERTEX (node) and EDGE (a connection between two vertices).
 * DIRECTED: edges have a direction (A follows B). UNDIRECTED: edges go both ways (A is friends with B).
 * WEIGHTED: each edge has a cost (distance, time, price).
 * PATH: a sequence of vertices joined by edges. CYCLE: a path that returns to its start.
 * CONNECTED: every vertex can reach every other. DAG: a Directed Acyclic Graph (dependencies, build steps).
 * (Trees are connected graphs with no cycles. Linked lists are very thin trees.)
 *
 *                       adjacency MATRIX (V x V booleans)   adjacency LIST (each vertex -> its neighbours)
 *   memory              O(V^2)                              O(V + E)
 *   is there A->B?      O(1)                                O(degree of A), or O(1) with a Set
 *   neighbours of A     O(V) (scan a whole row)             O(degree of A)
 *
 * A social network has billions of users, each with a few hundred friends: very SPARSE (E is much
 * smaller than V^2). A matrix would need 10^18 cells, so it must be an adjacency list. Matrices suit
 * small or DENSE graphs.
 *
 * Remember:
 * - Most real graphs are sparse: use adjacency lists (Map<T, List<T>> or Map<T, Set<T>>).
 * - V = vertices, E = edges. Graph algorithms are usually O(V + E).
 */
public final class Q1 {

    public static void main(String[] args) {
        System.out.println("See the comment above: this question is about definitions.");
    }
}
