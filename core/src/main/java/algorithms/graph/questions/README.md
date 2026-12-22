# Graphs: practice questions

Up to 10 questions, from very easy ("just define it") to medium ("use it to do this"). Later questions may build on earlier answers.
- Model answers: [`answers/`](answers/), one class per question (`Q1.java`, `Q2.java`, ...). Facts worth memorising are listed under **Remember**.
- My attempts: [`attempts/`](attempts/), with matching names, written before looking at the answers
- In the test data, a line with no semicolon is something to print (or work out), and the comment after it is the result to expect.
- Reference implementation: [`examples/`](../examples/)

| # | Topic | Difficulty | Builds on |
|---|---|---|---|
| 1 | Graph vocabulary and representations | Very easy | |
| 2 | An adjacency-list graph | Easy | Q1 |
| 3 | Breadth-first search and shortest paths | Medium | Q2, [queue](../../queue/notes/README.md) |
| 4 | Depth-first search and connected components | Medium | Q2, [stack](../../stack/notes/README.md) |
| 5 | Topological sort and cycle detection | Medium | Q3 |
| 6 | A grid as a graph: counting islands | Medium | Q4 |
| 7 | Dijkstra's shortest path | Medium | Q3, [heap](../../heap/notes/README.md) |

---

## Q1: Graph vocabulary and representations
Define vertex, edge, directed and undirected, weighted, path, cycle, connected and DAG. Compare an adjacency matrix with an adjacency list in memory use and in the cost of "is there an edge A→B?" and "list A's neighbours". Which suits a social network? Answer in comments.

## Q2: An adjacency-list graph
*Builds on Q1.*
Write:
```java
static final class Graph<T> {
    private final Map<T, Set<T>> adjacency = new LinkedHashMap<>();    // keeps insertion order, so output is predictable
    void addVertex(T v)                // does nothing if it's already there
    void addEdge(T a, T b)             // undirected: adds both directions, and adds missing vertices
    Set<T> neighbours(T v)             // empty set for an unknown vertex
    Set<T> vertices()
}
static Graph<String> friendships()
// Alice-Bob, Alice-Carol, Bob-Dave, Carol-Dave, Dave-Eve, Frank-Grace (a separate group), and Heidi with no friends
```
Print each person with their friends. Q3–Q4 reuse `friendships()`.

Expected:
```
Alice -> [Bob, Carol]
Bob -> [Alice, Dave]
Carol -> [Alice, Dave]
Dave -> [Bob, Carol, Eve]
Eve -> [Dave]
Frank -> [Grace]
Grace -> [Frank]
Heidi -> []
```

## Q3: Breadth-first search and shortest paths
*Builds on Q2 and [queue](../../queue/notes/README.md).*
Write:
```java
static <T> List<T> bfsOrder(Q2.Graph<T> g, T start)                 // the order BFS visits the nodes reachable from start
static <T> List<T> shortestPath(Q2.Graph<T> g, T from, T to)         // fewest edges, e.g. [Alice, Bob, Dave, Eve];
                                                                      // an empty list if there's no path
```
For the path, remember each node's parent (`Map<T, T>`) as you visit it, then walk back from `to`. Why does BFS find the shortest path in an unweighted graph?

**Test data:**
```java
Q2.Graph<String> g = Q2.friendships();
bfsOrder(g, "Alice")                  // [Alice, Bob, Carol, Dave, Eve]
shortestPath(g, "Alice", "Eve")       // [Alice, Bob, Dave, Eve]
shortestPath(g, "Alice", "Frank")     // []
shortestPath(g, "Alice", "Alice")     // [Alice]
```

## Q4: Depth-first search and connected components
*Builds on Q2 and [stack](../../stack/notes/README.md).*
Write:
```java
static <T> void dfsRecursive(Q2.Graph<T> g, T node, Set<T> visited, List<T> order)    // adds nodes to order as it visits them
static <T> List<T> dfsIterative(Q2.Graph<T> g, T start)                               // with an explicit stack (ArrayDeque)
static <T> List<List<T>> components(Q2.Graph<T> g)                                    // each separate group of friends
```
Print both DFS orders from Alice (they may differ: why?), and the components of `friendships()` (3 groups).

Expected: the recursive order is `[Alice, Bob, Dave, Carol, Eve]`. The iterative one may differ, but must have the same five people. The components are Alice's group of five, `[Frank, Grace]` and `[Heidi]`.

## Q5: Topological sort and cycle detection
*Builds on Q3.*
Write:
```java
static List<String> buildOrder(Map<String, List<String>> dependencies)
// key = a task, value = the tasks it needs first; returns a valid order using Kahn's algorithm;
// throws IllegalStateException("cycle among [...]") if the tasks can't all be ordered
```
For `compile → [download]`, `test → [compile]`, `javadoc → [compile]`, `package → [test, javadoc]`, `publish → [package]` (in a `LinkedHashMap`), the order is `[download, compile, test, javadoc, package, publish]`. Then copy the map, add `download → [publish]` (which makes a cycle), and catch the exception.

## Q6: A grid as a graph: counting islands
*Builds on Q4.*
Write:
```java
private static final int[] DR = {-1, 1, 0, 0};     // row and column offsets of the 4 neighbours
private static final int[] DC = {0, 0, -1, 1};
static int countIslands(char[][] grid)              // counts groups of '1's joined up, down, left or right
private static void sink(char[][] grid, int r, int c)    // DFS: turns this island's cells into '0' so they're not counted again
```
Each cell is a vertex, with edges to its 4 neighbours: no graph object is needed. This grid has 4 islands (diagonal neighbours don't count as joined):
```
11000
11001
00100
00011
```

Turn it into a `char[][]` by calling `toCharArray()` on each line.

## Q7: Dijkstra's shortest path
*Builds on Q3 and [heap](../../heap/notes/README.md).*
Given:
```java
record Edge(String to, int minutes) { }
record Entry(String city, int distance) { }       // what goes in the priority queue
static Map<String, List<Edge>> roads()
// undirected roads: A-B 4, A-C 1, C-B 2, B-D 1, C-D 5, D-E 3
```
find the fastest time from A to every other city (`{A=0, B=3, C=1, D=4, E=7}`), using a `PriorityQueue<Entry>` ordered by distance. Remember each city's previous city, and print the route to E: `A -> C -> B -> D -> E (7 min)`. (You can write this in `main`, or in a `dijkstra` method.) Why does Dijkstra need a priority queue? Why does it fail with negative weights?
