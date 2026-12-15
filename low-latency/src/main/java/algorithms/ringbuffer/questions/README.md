# Ring buffer (SPSC): practice questions

Up to 10 questions, from very easy ("just define it") to medium ("use it to do this"). Later questions may build on earlier answers.
- Model answers: [`answers/`](answers/), one class per question (`Q1.java`, `Q2.java`, ...). Facts worth memorising are listed under **Remember**.
- My attempts: [`attempts/`](attempts/), with matching names, written before looking at the answers

- Reference implementation: [`examples/`](../examples/)

Do core's [queue](../../../../../../../core/src/main/java/algorithms/queue/questions/README.md) Q3 (a single-threaded circular buffer), and the features [VarHandles](../../../features/varhandles/questions/README.md) and [false sharing](../../../features/falsesharing/questions/README.md) first. SPSC means *single producer, single consumer*: exactly one thread offers and exactly one thread polls.

| # | Topic | Difficulty | Builds on |
|---|---|---|---|
| 1 | Sequences and masks: a single-threaded ring | Easy | core [queue](../../../../../../../core/src/main/java/algorithms/queue/questions/README.md) Q3 |
| 2 | Making it thread-safe for one producer and one consumer | Medium | Q1, [VarHandles](../../../features/varhandles/questions/README.md) Q4 |
| 3 | Padding and cached sequences | Medium | Q2, [false sharing](../../../features/falsesharing/questions/README.md) Q6 |
| 4 | Batching: draining everything available | Medium | Q3 |
| 5 | Putting it together: against `ArrayBlockingQueue` | Medium | Q3, Q4 |

---

## Q1: Sequences and masks: a single-threaded ring
Build a fixed-capacity ring of `long` values using two ever-increasing `long` sequences (`head` and `tail`) instead of wrapping indexes. The capacity is a power of two and the slot is `sequence & mask`. How do you tell full from empty? Why won't the sequences overflow?

## Q2: Making it thread-safe for one producer and one consumer
*Builds on Q1 and [VarHandles](../../../features/varhandles/questions/README.md) Q4.*
Make Q1's ring safe for one producer thread and one consumer thread using only `setRelease`/`getAcquire`, with no locks and no compare-and-set. Test it with 10 million values, checking order and sum. Why does a second producer break it?

## Q3: Padding and cached sequences
*Builds on Q2 and [false sharing](../../../features/falsesharing/questions/README.md) Q6.*
Pad `head` and `tail` onto separate cache lines, and let each side keep a cached copy of the other's sequence. Measure the throughput before and after.

## Q4: Batching: draining everything available
*Builds on Q3.*
Add `drain(handler)`, which processes every available element and then publishes the new head once. Give the consumer a fixed "flush" cost of about 0.5 µs, and compare flushing after every `poll()` with flushing once per `drain()`. Why does batching help so much under load?

## Q5: Putting it together: against `ArrayBlockingQueue`
*Builds on Q3 and Q4.*
Make the ring generic (`SpscRingBuffer<E>` over an `Object[]`), then compare its throughput and allocation with `ArrayBlockingQueue` and `ConcurrentLinkedQueue` for one producer and one consumer.
