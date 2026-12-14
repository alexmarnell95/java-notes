# Linked list: practice questions

Up to 10 questions, from very easy ("just define it") to medium ("use it to do this"). Later questions may build on earlier answers.
- Model answers: [`answers/`](answers/), one class per question (`Q1.java`, `Q2.java`, ...). Facts worth memorising are listed under **Remember**.
- My attempts: [`attempts/`](attempts/), with matching names, written before looking at the answers
- Reference implementation: [`examples/`](../examples/)

| # | Topic | Difficulty | Builds on |
|---|---|---|---|
| 1 | Nodes, head and tail | Very easy | |
| 2 | Removing elements | Easy | Q1 |
| 3 | Generic and iterable | Easy–medium | Q2, [generics](../../../features/generics/notes/README.md) |
| 4 | Reverse a list in place | Medium | Q1 |
| 5 | Slow and fast pointers: middle node and cycle detection | Medium | Q1 |
| 6 | Doubly linked list | Medium | Q2 |
| 7 | Merge two sorted lists | Medium | Q1 |

---

## Q1: Nodes, head and tail
Build a singly linked list of `int`s with a `Node` class, `head`, `tail` and `size`. Implement `addFirst`, `addLast`, `get(index)` and `toString`. Give the Big-O of each, and compare them with `ArrayList`.

## Q2: Removing elements
*Builds on Q1.*
Add `removeFirst()` and `remove(int value)`, which removes the first match. Handle these cases: an empty list, removing the head, removing the tail, and the only element.

## Q3: Generic and iterable
*Builds on Q2 and [generics](../../../features/generics/notes/README.md).*
Make it `MyLinkedList<E>`, which implements `Iterable<E>`, so it works in a for-each loop. Use `Objects.equals` in `remove`, so `null` elements work.

## Q4: Reverse a list in place
*Builds on Q1.*
Reverse a linked list by re-pointing the `next` references, without creating new nodes. Write an iterative version and a recursive one.

## Q5: Slow and fast pointers: middle node and cycle detection
*Builds on Q1.*
- Find the middle node in one pass, without knowing the size.
- Detect whether a list has a cycle (the last node points back into the list) using O(1) extra memory.

## Q6: Doubly linked list
*Builds on Q2.*
Build a doubly linked list with `prev` and `next` and sentinel head and tail nodes. Support `addLast`, `removeLast` and `remove(Node)`, all in O(1). Why can't a singly linked list remove its last node in O(1)? Why do sentinels simplify the code?

## Q7: Merge two sorted lists
*Builds on Q1.*
Merge two sorted linked lists into one sorted list by re-linking the existing nodes. Use a dummy head node.
