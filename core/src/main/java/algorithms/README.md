# Core Java: algorithms

This folder covers data structures and algorithms you **build yourself**. Java's own versions (`ArrayList`, `HashMap`, `PriorityQueue`, ...) are in [`../features/collections/`](../features/collections/). Implementing them yourself shows how they work and why they cost what they do.

## Setup
Same layout as [`features`](../features/README.md):
```
<topic>/
  examples/      A working implementation you can run
  questions/
    README.md    Up to 10 questions, from very easy to medium
    answers/     Model answers: Q1.java, Q2.java, ...
    attempts/    My own attempts, with names matching the answers
  notes/
    README.md    How it works, Big-O of each operation, gotchas
```
Java packages follow the folders, e.g. `package algorithms.linkedlist.examples;`.

### Working through a topic
1. Write down in the notes how it works and the Big-O of each operation.
2. Implement it yourself in `examples/`. Make it generic (`MyLinkedList<E>`) so you also practise [generics](../features/generics/notes/README.md).
3. Compare your version with the JDK's: what does the real one do differently, and why?
4. Do the questions: attempts first, then the answers.

Start these once you've reached [collections](../features/collections/notes/README.md) in the features list.

## Priority order
| # | Topic | Why at this point | Done |
|---|---|---|---|
| 1 | [Searching](searching/notes/README.md) | Linear vs binary search: the simplest way into Big-O. | |
| 2 | [Sorting](sorting/notes/README.md) | Start with the simple sorts (insertion, bubble), then merge sort and quick sort. They introduce recursion and divide and conquer. | |
| 3 | [Linked list](linkedlist/notes/README.md) | Your first node-and-pointer structure. Everything after builds on it. | |
| 4 | [Stack](stack/notes/README.md) | Quick to build on an array or a linked list. Shows LIFO and how a call stack works. | |
| 5 | [Queue](queue/notes/README.md) | FIFO and circular buffers. The circular buffer comes back in `low-latency`. | |
| 6 | [Hash map](hashmap/notes/README.md) | Hashing, buckets, collisions and resizing. Uses [equals and hashCode](../features/equalshashcode/notes/README.md). | |
| 7 | [Trees](tree/notes/README.md) | Binary trees and BSTs: recursion on data structures and the different traversals. | |
| 8 | [Heap](heap/notes/README.md) | A tree stored in an array. Afterwards, go back and add heap sort to [sorting](sorting/notes/README.md). | |
| 9 | [Graphs](graph/notes/README.md) | BFS uses your queue, DFS uses your stack (or recursion), and Dijkstra uses your heap. It brings everything together. | |
