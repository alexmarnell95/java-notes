# Queue: practice questions

Up to 10 questions, from very easy ("just define it") to medium ("use it to do this"). Later questions may build on earlier answers.
- Model answers: [`answers/`](answers/), one class per question (`Q1.java`, `Q2.java`, ...). Facts worth memorising are listed under **Remember**.
- My attempts: [`attempts/`](attempts/), with matching names, written before looking at the answers
- In the test data, a line with no semicolon is something to print (or work out), and the comment after it is the result to expect.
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

In `main`, offer `"first"`, `"second"` and `"third"` to a `Queue<String> queue = new ArrayDeque<>()`, and poll them all, printing each. Then show the difference on the empty queue: `poll()` and `peek()` return `null`, while `remove()` and `element()` throw (catch and print the exception).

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
Both `offer` and `poll` must be O(1). Don't forget to update `tail` when the last element is polled.

**Test data:**
```java
LinkedQueue<String> queue = new LinkedQueue<>();
queue.offer("a");
queue.offer("b");
queue.offer("c");
queue.size()    // 3
queue.peek()    // a
queue.poll()    // a
queue.poll()    // b
queue.poll()    // c
queue.poll()    // null
queue.offer("d");
queue.poll()    // d: works again after being emptied
```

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
How do you tell "full" from "empty"? Why is this structure so popular in low-latency systems?

**Test data:**
```java
CircularBuffer<String> buffer = new CircularBuffer<>(4);
buffer.offer("A");
buffer.offer("B");
buffer.offer("C");
buffer.poll()        // A
buffer               // [null, B, C, null] head=1 tail=3 count=2
buffer.offer("D");
buffer.offer("E");   // wraps round to slot 0
buffer               // [E, B, C, D] head=1 tail=1 count=4
buffer.offer("F")    // false: it's full
buffer.poll() + buffer.poll() + buffer.poll() + buffer.poll()    // BCDE
buffer.poll()        // null
```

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
Test it with the elements wrapped around the end of the array when it grows (as below). Why can't you just `Arrays.copyOf` the array?

**Test data:**
```java
GrowableQueue<Integer> queue = new GrowableQueue<>();
queue.offer(1);
queue.offer(2);
queue.poll()     // 1
queue.offer(3);  // wraps round to index 0
queue.offer(4);  // full and wrapped, so it grows
queue.offer(5);
queue.poll()     // 2
queue.poll()     // 3
queue.poll()     // 4
queue.poll()     // 5
queue.poll()     // null
```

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

**Test data:**
```java
TwoStackQueue<Integer> queue = new TwoStackQueue<>();
queue.offer(1);
queue.offer(2);
queue.offer(3);
queue.poll()     // 1
queue.offer(4);
queue.poll()     // 2
queue.poll()     // 3
queue.poll()     // 4
queue.poll()     // null
```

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
`add` must be O(1) (don't loop over the window) and allocate nothing. Until `size` prices have been added, it's the average of the ones so far.

**Test data:**
```java
MovingAverage average = new MovingAverage(3);
average.add(10)    // 10.0
average.add(20)    // 15.0
average.add(30)    // 20.0
average.add(40)    // 30.0: the 10 has dropped out
average.add(50)    // 40.0
```
