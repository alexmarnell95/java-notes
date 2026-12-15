# Lock-free stack: practice questions

Up to 10 questions, from very easy ("just define it") to medium ("use it to do this"). Later questions may build on earlier answers.
- Model answers: [`answers/`](answers/), one class per question (`Q1.java`, `Q2.java`, ...). Facts worth memorising are listed under **Remember**.
- My attempts: [`attempts/`](attempts/), with matching names, written before looking at the answers

- Reference implementation: [`examples/`](../examples/)

Do core's [stack](../../../../../../../core/src/main/java/algorithms/stack/questions/README.md) and the [VarHandles](../../../features/varhandles/questions/README.md) Q3 (compare-and-set) first. This is the *Treiber stack* (1986): the simplest lock-free data structure, and the usual introduction to compare-and-set loops and the ABA problem.

| # | Topic | Difficulty | Builds on |
|---|---|---|---|
| 1 | A Treiber stack: `push` and `pop` with compare-and-set | Easy–medium | [VarHandles](../../../features/varhandles/questions/README.md) Q3 |
| 2 | Lock-free, wait-free and blocking | Easy | Q1 |
| 3 | The ABA problem | Medium | Q1 |
| 4 | Contention: counting failed CAS, and backing off | Medium | Q1 |
| 5 | Putting it together: against locks and the JDK | Medium | Q2, Q4 |

---

## Q1: A Treiber stack: `push` and `pop` with compare-and-set
Implement a stack of linked nodes whose `head` is an `AtomicReference`. `push` and `pop` read the head, prepare the change, and `compareAndSet` it, retrying on failure. Test it with 4 threads each pushing and popping 1 million times.

## Q2: Lock-free, wait-free and blocking
*Builds on Q1.*
What do *blocking*, *lock-free* and *wait-free* mean? Which is the Treiber stack? Show what happens to a `synchronized` stack's other threads when the thread holding the lock is paused, compared with the lock-free stack.

## Q3: The ABA problem
*Builds on Q1.*
Replay, step by step, an interleaving where a pop's `compareAndSet` succeeds even though the stack changed in between, and corrupts it. Why can't this happen in Q1's stack in Java, and when *can* it? Fix it with `AtomicStampedReference`.

## Q4: Contention: counting failed CAS, and backing off
*Builds on Q1.*
Count how many `compareAndSet` attempts fail with 1, 2, 4 and 8 threads. Add a short spinning backoff after a failure, and compare throughput and failures.

## Q5: Putting it together: against locks and the JDK
*Builds on Q2 and Q4.*
Benchmark your stack (with and without Q4's backoff) against a `synchronized` `ArrayDeque` and `ConcurrentLinkedDeque` with 1 and 4 threads. When does lock-free win, and when doesn't it?
