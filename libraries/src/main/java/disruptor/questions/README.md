# Disruptor: practice questions

Up to 10 questions, from very easy ("just define it") to medium ("use it to do this"). Later questions may build on earlier answers.
- Model answers: [`answers/`](answers/), one class per question (`Q1.java`, `Q2.java`, ...). Facts worth memorising are listed under **Remember**.
- My attempts: [`attempts/`](attempts/), with matching names, written before looking at the answers

These use the LMAX Disruptor 4. The [Agrona](../../agrona/questions/README.md) questions on queues and idle strategies are useful background.

| # | Topic | Difficulty | Builds on |
|---|---|---|---|
| 1 | What the Disruptor is: a first ring buffer | Very easy | [concurrency](../../../../../../core/src/main/java/features/concurrency/questions/README.md) |
| 2 | Batching with `endOfBatch` | Easy–medium | Q1 |
| 3 | Pipelines and diamonds: handler dependencies | Medium | Q1 |
| 4 | Wait strategies | Medium | Q1, [Agrona Q6](../../agrona/questions/README.md) |
| 5 | Single and multiple producers | Medium | Q1 |
| 6 | Exceptions in handlers | Easy–medium | Q1 |
| 7 | Putting it together: Disruptor vs `ArrayBlockingQueue` | Medium | Q2, Q5 |

---

## Q1: What the Disruptor is: a first ring buffer
What is the Disruptor, and what problem did LMAX build it for? What are the ring buffer, the events, sequences and event handlers? Publish 5 events and print them from a handler. Why are events mutable and reused?

## Q2: Batching with `endOfBatch`
*Builds on Q1.*
A handler must write events to a slow "disk", where each write has a fixed cost. Use `endOfBatch` to write once per batch instead of once per event. Measure how many batches there were and how big they were. Why does batching happen *automatically* when the consumer falls behind?

## Q3: Pipelines and diamonds: handler dependencies
*Builds on Q1.*
Build the classic LMAX setup: a *journal* handler and a *replication* handler run in parallel, and a *business logic* handler runs only after both have seen each event. Prove the ordering. How is this different from chaining queues?

## Q4: Wait strategies
*Builds on Q1 and [Agrona Q6](../../agrona/questions/README.md).*
Measure the delay before an idle consumer notices a new event with `BlockingWaitStrategy`, `SleepingWaitStrategy`, `YieldingWaitStrategy` and `BusySpinWaitStrategy`. When would you use each one?

## Q5: Single and multiple producers
*Builds on Q1.*
Publish from three threads with `ProducerType.MULTI`, and check that nothing is lost. Compare one thread publishing with `SINGLE` and with `MULTI`. What goes wrong if you declare `SINGLE` but publish from several threads?

## Q6: Exceptions in handlers
*Builds on Q1.*
What happens by default when a handler throws? Show the consequence for the producer. Install an exception handler that logs the problem and carries on.

## Q7: Putting it together: Disruptor vs `ArrayBlockingQueue`
*Builds on Q2 and Q5.*
Pass 10 million values from one thread to another through an `ArrayBlockingQueue<Long>` and through a Disruptor. Compare the time and the bytes allocated. Explain where the differences come from.
