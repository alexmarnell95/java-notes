# MPSC queue: practice questions

Up to 10 questions, from very easy ("just define it") to medium ("use it to do this"). Later questions may build on earlier answers.
- Model answers: [`answers/`](answers/), one class per question (`Q1.java`, `Q2.java`, ...). Facts worth memorising are listed under **Remember**.
- My attempts: [`attempts/`](attempts/), with matching names, written before looking at the answers

- Reference implementation: [`examples/`](../examples/)

Do the [ring buffer](../../ringbuffer/questions/README.md) and [lock-free stack](../../lockfreestack/questions/README.md) first. MPSC means *multiple producers, single consumer*: the most common shape in low-latency systems, where many threads send work to one thread that owns some state (an order book, a socket, a log file).

| # | Topic | Difficulty | Builds on |
|---|---|---|---|
| 1 | Why the SPSC ring breaks with two producers | Easy | [ring buffer](../../ringbuffer/questions/README.md) Q2 |
| 2 | Claiming slots with compare-and-set | Medium | Q1, [lock-free stack](../../lockfreestack/questions/README.md) Q1 |
| 3 | Claimed is not published: the consumer side | Medium | Q2 |
| 4 | An unbounded linked MPSC queue | Medium | Q3 |
| 5 | Putting it together: against the JDK queues | Medium | Q3, Q4 |

---

## Q1: Why the SPSC ring breaks with two producers
Run the ring buffer's SPSC queue with two producer threads. Count lost and duplicated values, and explain exactly how they happen.

## Q2: Claiming slots with compare-and-set
*Builds on Q1 and the [lock-free stack](../../lockfreestack/questions/README.md) Q1.*
Make producers *claim* a sequence by compare-and-set on the tail before writing their slot. Why can't they use `getAndIncrement` on a bounded queue? What does the consumer still need to know?

## Q3: Claimed is not published: the consumer side
*Builds on Q2.*
Producers finish writing their slots in any order. Make each slot carry its own "published" signal (here, the element being non-null), and make the consumer wait for the slot rather than read the tail. Test with 4 producers, checking that nothing is lost and that each producer's messages arrive in order.

## Q4: An unbounded linked MPSC queue
*Builds on Q3.*
Build Vyukov's linked MPSC queue: producers `getAndSet` the tail to their new node and then link the old tail to it; the consumer follows `next` pointers. Why are producers wait-free here? What is the brief "gap" the consumer can see?

## Q5: Putting it together: against the JDK queues
*Builds on Q3 and Q4.*
Benchmark your bounded and linked MPSC queues against `ArrayBlockingQueue` and `ConcurrentLinkedQueue` with 3 producers and 1 consumer. Compare throughput and allocation.
