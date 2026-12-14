# Core Java: algorithms

This folder covers data structures and algorithms you **build yourself**. Java's own versions (`ArrayList`, `HashMap`, `PriorityQueue`, ...) are in [`../features/collections/`](../features/collections/). Implementing them yourself shows how they work and why they cost what they do.

## Setup
Same layout as [`features`](../features/README.md):
```
<topic>/
  examples/      A clean reference implementation you can run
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
2. Do the questions, which build the structure step by step: attempts first, then the answers. Make your versions generic (`MyLinkedList<E>`) so you also practise [generics](../features/generics/notes/README.md).
3. Compare your version with the reference in `examples/` and with the JDK's: what do they do differently, and why?

Start these once you've reached [collections](../features/collections/notes/README.md) in the features list.

## Priority order
| # | Topic | Why at this point | Done |
|---|---|---|---|
| 1 | [Searching](searching/notes/README.md) | Linear vs binary search: the simplest way into Big-O. | |
| 2 | [Recursion](recursion/notes/README.md) | Base cases and the call stack. Needed for merge sort, quick sort, trees and graphs. | |
| 3 | [Sorting](sorting/notes/README.md) | Start with the simple sorts (insertion, bubble), then merge sort and quick sort (divide and conquer). | |
| 4 | [Two pointers and sliding window](twopointers/notes/README.md) | A very common pattern for array and string problems, especially on sorted data. | |
| 5 | [Linked list](linkedlist/notes/README.md) | Your first node-and-pointer structure. Everything after builds on it. | |
| 6 | [Stack](stack/notes/README.md) | Quick to build on an array or a linked list. Shows LIFO and how a call stack works. | |
| 7 | [Queue](queue/notes/README.md) | FIFO and circular buffers. The circular buffer comes back in `low-latency`. | |
| 8 | [Hash map](hashmap/notes/README.md) | Hashing, buckets, collisions and resizing. Uses [equals and hashCode](../features/equalshashcode/notes/README.md). | |
| 9 | [LRU cache](lrucache/notes/README.md) | Combines your hash map and a doubly linked list. A classic interview question. | |
| 10 | [Trees](tree/notes/README.md) | Binary trees and BSTs: recursion on data structures and the different traversals. | |
| 11 | [Trie](trie/notes/README.md) | A tree specialised for strings and prefixes. | |
| 12 | [Heap](heap/notes/README.md) | A tree stored in an array. Afterwards, go back and add heap sort to [sorting](sorting/notes/README.md). | |
| 13 | [Graphs](graph/notes/README.md) | BFS uses your queue, DFS uses your stack (or recursion), and Dijkstra uses your heap. It brings everything together. | |
| 14 | [Dynamic programming](dynamicprogramming/notes/README.md) | Recursion plus caching. Hardest to spot, so it comes last. | |
