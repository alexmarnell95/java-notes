# Queue: practice questions

Up to 10 questions, from very easy ("just define it") to medium ("use it to do this"). Later questions may build on earlier answers.
- Model answers: [`answers/`](answers/), one class per question (`Q1.java`, `Q2.java`, ...). Facts worth memorising are listed under **Remember**.
- My attempts: [`attempts/`](attempts/), with matching names, written before looking at the answers
- Reference implementation: [`examples/`](../examples/)

| # | Topic | Difficulty | Builds on |
|---|---|---|---|
| 1 | FIFO and the `Queue` methods | Very easy | |
| 2 | A linked queue | Easy | Q1, [linked list](../../linkedlist/notes/README.md) |
| 3 | A bounded circular buffer | Medium | Q1 |
| 4 | A growable circular queue | Medium | Q3 |
| 5 | A queue built from two stacks | Medium | Q1, [stack](../../stack/notes/README.md) |
| 6 | A moving average with a circular buffer | Medium | Q3 |

---

## Q1: FIFO and the `Queue` methods
What does FIFO mean? Give three uses of queues. The `Queue` interface has two methods for each operation: `add`/`offer`, `remove`/`poll` and `element`/`peek`. How does each pair differ? Which implementations would you use? Answer in comments.

In `main`, show the difference on an empty `ArrayDeque`: `poll()` and `peek()` return `null`, while `remove()` and `element()` throw (catch and print the exception).

## Q2: A linked queue
*Builds on Q1 and [linked list](../../linkedlist/notes/README.md).*
Write:
```java
static final class LinkedQueue<E> {
    private static final class Node<E> { E value; Node<E> next; }
    private Node<E> head;      // poll from here
    private Node<E> tail;      // offer here
    private int size;
    boolean offer(E value)     // always true
    E poll()                   // null if empty
    E peek()                   // null if empty
    int size()
}
```
Both `offer` and `poll` must be O(1). Offer `a`, `b` and `c`, then poll until empty. Don't forget to update `tail` when the last element is polled.

## Q3: A bounded circular buffer
*Builds on Q1.*
Write a fixed-capacity queue in an array, with indexes that wrap around:
```java
static final class CircularBuffer<E> {
    private final Object[] slots;
    private int head;          // the next slot to read
    private int tail;          // the next slot to write
    private int count;
    CircularBuffer(int capacity)
    boolean offer(E value)     // false when full
    E poll()                   // null when empty
    public String toString()   // the raw slots plus the indexes, e.g. "[null, B, C, null] head=1 tail=3 count=2"
}
```
With capacity 4: offer `A, B, C`, poll one, offer `D` and `E` (`E` wraps around to slot 0), try to offer `F` (refused: it's full), then poll everything. Print the buffer after the main steps. How do you tell "full" from "empty"? Why is this structure so popular in low-latency systems?

## Q4: A growable circular queue
*Builds on Q3.*
Change Q3 so it doubles its capacity when full, instead of refusing:
```java
static final class GrowableQueue<E> {
    private Object[] slots = new Object[2];
    void offer(E value)        // grows when full
    private void grow()        // copies the elements into a twice-as-big array, in queue order, starting at index 0
    E poll()                   // null when empty
}
```
Test it with the elements wrapped around the end of the array when it grows (e.g. offer 2, poll 1, offer 3 more). Why can't you just `Arrays.copyOf` the array?

## Q5: A queue built from two stacks
*Builds on Q1 and [stack](../../stack/notes/README.md).*
Write:
```java
static final class TwoStackQueue<E> {
    // two stacks, e.g. Deque<E> in and out (used only with push/pop/isEmpty)
    void offer(E value)        // push onto `in`
    E poll()                   // if `out` is empty, move everything from `in` to `out` first; null if both are empty
}
```
Explain why each operation is O(1) *amortised*, even though one `poll` can move many elements.

## Q6: A moving average with a circular buffer
*Builds on Q3.*
Write:
```java
static final class MovingAverage {
    private final double[] window;
    private int next;          // where the next price goes
    private int count;         // how many prices so far, up to window.length
    private double sum;        // the running total of the prices in the window
    MovingAverage(int size)
    double add(double price)   // adds a price, and returns the average of the last `size` prices
}
```
`add` must be O(1) (don't loop over the window) and allocate nothing. With size 3, adding 10, 20, 30, 40 returns 10, 15, 20, 30.
