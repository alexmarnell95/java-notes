# Heap: practice questions

Up to 10 questions, from very easy ("just define it") to medium ("use it to do this"). Later questions may build on earlier answers.
- Model answers: [`answers/`](answers/), one class per question (`Q1.java`, `Q2.java`, ...). Facts worth memorising are listed under **Remember**.
- My attempts: [`attempts/`](attempts/), with matching names, written before looking at the answers
- Reference implementation: [`examples/`](../examples/)

| # | Topic | Difficulty | Builds on |
|---|---|---|---|
| 1 | What a binary heap is | Very easy | [trees](../../tree/notes/README.md) |
| 2 | Insert: sift up | Easy–medium | Q1 |
| 3 | Remove the minimum: sift down | Medium | Q2 |
| 4 | Generic heap with a `Comparator`, and O(n) heapify | Medium | Q3 |
| 5 | Heap sort | Medium | Q4, [sorting](../../sorting/notes/README.md) |
| 6 | Top k with `PriorityQueue` | Easy–medium | Q1 |
| 7 | Running median with two heaps | Medium | Q6 |

---

## Q1: What a binary heap is
What's the heap property for a min-heap? Why is a heap stored in an array instead of with nodes? Give the index formulas for a node's parent and children. What do `insert`, `peek` and `poll` cost?

## Q2: Insert: sift up
*Builds on Q1.*
Implement an `int` min-heap backed by a growable array, with `insert` (add at the end, then sift up) and `peek`.

## Q3: Remove the minimum: sift down
*Builds on Q2.*
Add `poll()`: move the last element to the root, then sift it down. Use it to print 10 random numbers in sorted order.

## Q4: Generic heap with a `Comparator`, and O(n) heapify
*Builds on Q3.*
Make it `MyPriorityQueue<E>` with a `Comparator<? super E>`. Add a constructor that builds the heap from a collection in O(n), by sifting down from the last parent backwards. Why is that O(n) and not O(n log n)?

## Q5: Heap sort
*Builds on Q4 and [sorting](../../sorting/notes/README.md).*
Sort an array in place with a *max*-heap: heapify, then repeatedly swap the root to the end and sift down. What are its time and space costs? Is it stable?

## Q6: Top k with `PriorityQueue`
*Builds on Q1.*
Find the 3 largest trades out of 1,000,000 using a min-heap of size 3. Why a *min*-heap for the *largest*? Compare O(n log k) with sorting everything.

## Q7: Running median with two heaps
*Builds on Q6.*
As numbers arrive one by one, report the median after each, in O(log n) per number. Use a max-heap for the lower half and a min-heap for the upper half.
