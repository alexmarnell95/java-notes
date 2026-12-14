# Graphs: practice questions

Up to 10 questions, from very easy ("just define it") to medium ("use it to do this"). Later questions may build on earlier answers.
- Model answers: [`answers/`](answers/), one class per question (`Q1.java`, `Q2.java`, ...). Facts worth memorising are listed under **Remember**.
- My attempts: [`attempts/`](attempts/), with matching names, written before looking at the answers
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
Define vertex, edge, directed and undirected, weighted, path, cycle, connected and DAG. Compare an adjacency matrix with an adjacency list in memory use and in the cost of "is there an edge A→B?" and "list A's neighbours". Which suits a social network?

## Q2: An adjacency-list graph
*Builds on Q1.*
Build a generic undirected `Graph<T>` with `addVertex`, `addEdge` and `neighbours`, using `Map<T, Set<T>>`. Load a small friendship network and print it.

## Q3: Breadth-first search and shortest paths
*Builds on Q2 and [queue](../../queue/notes/README.md).*
Use BFS to print the order nodes are visited from a starting node. Then find the shortest path (fewest edges) between two people, and print the path itself. Why does BFS find the shortest path in an unweighted graph?

## Q4: Depth-first search and connected components
*Builds on Q2 and [stack](../../stack/notes/README.md).*
Write DFS twice: recursively, and iteratively with a stack. Then use DFS to count the connected components (separate groups of friends).

## Q5: Topological sort and cycle detection
*Builds on Q3.*
Given task dependencies (`compile` needs `download`, `test` needs `compile`, and so on), produce a valid build order using Kahn's algorithm. Detect when the dependencies contain a cycle.

## Q6: A grid as a graph: counting islands
*Builds on Q4.*
In a grid of `'1'` (land) and `'0'` (water), count the islands. Each cell is a vertex, with edges to its 4 neighbours. No graph object is needed.

## Q7: Dijkstra's shortest path
*Builds on Q3 and [heap](../../heap/notes/README.md).*
Given a weighted graph of cities and travel times, find the fastest route from A to every other city, and print the route to one of them. Why does Dijkstra need a priority queue? Why does it fail with negative weights?
