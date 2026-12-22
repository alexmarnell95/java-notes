# Heap: practice questions

Up to 10 questions, from very easy ("just define it") to medium ("use it to do this"). Later questions may build on earlier answers.
- Model answers: [`answers/`](answers/), one class per question (`Q1.java`, `Q2.java`, ...). Facts worth memorising are listed under **Remember**.
- My attempts: [`attempts/`](attempts/), with matching names, written before looking at the answers
- In the test data, a line with no semicolon is something to print (or work out), and the comment after it is the result to expect.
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
What's the heap property for a min-heap? Why is a heap stored in an array instead of with nodes? Give the index formulas for a node's parent and children. What do `insert`, `peek` and `poll` cost? Answer in comments.

In `main`, check your formulas on the heap `{1, 3, 2, 7, 4, 5}`: print each value with its parent and children. For example, 3 (index 1) has the parent 1 and the children 7 and 4; 2 (index 2) has the parent 1 and one child, 5.

## Q2: Insert: sift up
*Builds on Q1.*
Write:
```java
static class IntMinHeap {           // not final: Q3 extends it
    int[] heap = new int[4];        // grows (doubles) when full
    int size;
    void insert(int value)          // add at the end, then sift up
    private void siftUp(int i)      // swap with the parent while smaller than it
    int peek()                      // the smallest; NoSuchElementException if empty
    void swap(int i, int j)
    public String toString()        // the array contents in heap order, e.g. "[1, 3, 2, 7, 5]"
}
```
Insert `5, 7, 3, 9, 1` and print the heap and `peek()` after each insert:

| Insert | Heap | `peek()` |
|---|---|---|
| 5 | `[5]` | 5 |
| 7 | `[5, 7]` | 5 |
| 3 | `[3, 7, 5]` | 3 |
| 9 | `[3, 7, 5, 9]` | 3 |
| 1 | `[1, 3, 5, 9, 7]` | 1 |

## Q3: Remove the minimum: sift down
*Builds on Q2.*
Extend Q2's heap:
```java
static final class IntMinHeap extends Q2.IntMinHeap {
    int poll()                      // remove and return the smallest; NoSuchElementException if empty
    private void siftDown(int i)    // swap with the smaller child while bigger than it
    boolean isEmpty()
}
```
`poll` moves the last element to the root, then sifts it down. Use it to print these 10 numbers in sorted order: `34, 85, 50, 36, 80, 44, 68, 49, 64, 54`.

## Q4: Generic heap with a `Comparator`, and O(n) heapify
*Builds on Q3.*
Write:
```java
static final class MyPriorityQueue<E> {
    private Object[] heap;
    private int size;
    private final Comparator<? super E> comparator;
    MyPriorityQueue(Comparator<? super E> comparator)
    MyPriorityQueue(Collection<? extends E> values, Comparator<? super E> comparator)
                                    // builds the heap in O(n): copy the values in, then sift down
                                    // from the last parent back to the root
    void offer(E value)
    E peek()                        // null if empty
    E poll()                        // null if empty
    int size()
    // private helpers: less(i, j), siftUp(i), siftDown(i), swap(i, j)
}
record Task(String name, int priority) { }
```
Build one from `("email", 3)`, `("outage", 1)`, `("lunch", 5)` and `("review", 2)` with the heapify constructor, comparing by priority (1 = most urgent). Then `offer` `("deploy", 2)`, and poll them all: `outage`, then `deploy` and `review` (in either order, since they tie), `email` and `lunch`. Then build a max-heap of `List.of(4, 9, 1, 7)` with `Comparator.reverseOrder()` and `peek` it (9). Why is the heapify constructor O(n) and not O(n log n)?

## Q5: Heap sort
*Builds on Q4 and [sorting](../../sorting/notes/README.md).*
Write:
```java
static void heapSort(int[] a)                               // in place, ascending
private static void siftDown(int[] a, int i, int size)     // max-heap sift down within a[0..size-1]
private static void swap(int[] a, int i, int j)
```
Turn the array into a *max*-heap (heapify), then repeatedly swap the root (the biggest) to the end of the unsorted part, shrink it by one, and sift down. Test it on the small array below, then on 1,000,000 random numbers (`new Random(1).ints(1_000_000).toArray()`) against `Arrays.sort` on a copy. What are its time and space costs? Is it stable?

**Test data:**
```java
int[] a = {12, 11, 13, 5, 6, 7};
heapSort(a);
a              // [5, 6, 7, 11, 12, 13]
```

## Q6: Top k with `PriorityQueue`
*Builds on Q1.*
Write:
```java
static List<Long> topK(long[] values, int k)    // the k largest, biggest first; O(n log k)
```
using a `PriorityQueue<Long>` min-heap that never holds more than `k` values. Test it on the small array below. Then find the 3 largest of 1,000,000 random trade sizes (`new Random(1).longs(1_000_000, 1, 1_000_000_000L).toArray()`), and check the answer by sorting a copy. Why a *min*-heap for the *largest*? Compare O(n log k) with sorting everything.

**Test data:**
```java
topK(new long[] {5, 1, 9, 3, 7, 2, 8}, 3)    // [9, 8, 7]
```

For the random trade sizes, the answer is `[999998853, 999997424, 999995880]`.

## Q7: Running median with two heaps
*Builds on Q6.*
Make the `Q7` class itself the running median:
```java
private final PriorityQueue<Integer> lower = new PriorityQueue<>(Comparator.reverseOrder());   // max-heap: the lower half
private final PriorityQueue<Integer> upper = new PriorityQueue<>();                            // min-heap: the upper half
void add(int value)        // O(log n); keeps lower the same size as upper, or one bigger
double median()            // the middle value, or the average of the two middle values
```
Add `5, 15, 1, 3, 8, 7, 9` one at a time, printing the median after each (5, 10, 5, 4, 5, 6, 7).
