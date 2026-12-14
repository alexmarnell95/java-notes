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
What does FIFO mean? Give three uses of queues. The `Queue` interface has two methods for each operation: `add`/`offer`, `remove`/`poll` and `element`/`peek`. How does each pair differ? Which implementations would you use?

## Q2: A linked queue
*Builds on Q1 and [linked list](../../linkedlist/notes/README.md).*
Implement a generic queue with linked nodes: `offer` at the tail and `poll` at the head, both O(1). `poll` on an empty queue returns `null`.

## Q3: A bounded circular buffer
*Builds on Q1.*
Implement a fixed-capacity queue in an array, with `head` and `tail` indexes that wrap around. `offer` returns `false` when full. How do you tell "full" from "empty"? Why is this structure so popular in low-latency systems?

## Q4: A growable circular queue
*Builds on Q3.*
Change Q3 so it doubles its capacity when full, instead of refusing. Why can't you just `Arrays.copyOf` the array?

## Q5: A queue built from two stacks
*Builds on Q1 and [stack](../../stack/notes/README.md).*
Implement a queue using only two stacks. Explain why each operation is O(1) *amortised*, even though one `poll` can move many elements.

## Q6: A moving average with a circular buffer
*Builds on Q3.*
Keep the average of the last N prices as new prices arrive, in O(1) per price and with no allocation per price.
