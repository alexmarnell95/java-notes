# Object pool: practice questions

Up to 10 questions, from very easy ("just define it") to medium ("use it to do this"). Later questions may build on earlier answers.
- Model answers: [`answers/`](answers/), one class per question (`Q1.java`, `Q2.java`, ...). Facts worth memorising are listed under **Remember**.
- My attempts: [`attempts/`](attempts/), with matching names, written before looking at the answers

- Reference implementation: [`examples/`](../examples/)

Do [garbage-free code](../../../features/garbagefree/questions/README.md) Q2 (reusing objects) and the [ring buffer](../../ringbuffer/questions/README.md) first.

| # | Topic | Difficulty | Builds on |
|---|---|---|---|
| 1 | A simple single-threaded pool | Easy | [garbage-free](../../../features/garbagefree/questions/README.md) Q2 |
| 2 | Resetting objects, and catching use-after-release | Easy–medium | Q1 |
| 3 | Pools and threads | Medium | Q1, [lock-free stack](../../lockfreestack/questions/README.md) |
| 4 | When pooling isn't worth it | Medium | Q1 |
| 5 | Putting it together: a garbage-free pipeline between two threads | Medium | Q2, Q3, [ring buffer](../../ringbuffer/questions/README.md) |

---

## Q1: A simple single-threaded pool
Write an `ObjectPool<T>` that pre-creates objects with a factory, and has `acquire()` and `release(T)`. What should `acquire()` do when the pool is empty: grow, fail or wait?

## Q2: Resetting objects, and catching use-after-release
*Builds on Q1.*
Show the two classic pool bugs: an object that keeps old data because it wasn't reset, and code that keeps using an object after releasing it. Add a `reset()` contract and an optional debug check that catches double release and use after release.

## Q3: Pools and threads
*Builds on Q1 and the [lock-free stack](../../lockfreestack/questions/README.md).*
What goes wrong if two threads share Q1's pool? Compare three thread-safe designs: one pool per thread (`ThreadLocal`), a `synchronized` pool, and a lock-free pool. Which works when objects are released on a different thread from the one that acquired them?

## Q4: When pooling isn't worth it
*Builds on Q1.*
Use JMH to compare allocating vs pooling a small object (32 bytes) and a large one (a 64 KB `byte[]`). When does pooling pay off, and when is it slower or pointless?

## Q5: Putting it together: a garbage-free pipeline between two threads
*Builds on Q2, Q3 and the [ring buffer](../../ringbuffer/questions/README.md).*
A producer thread fills `Order` objects and sends them to a consumer thread through an SPSC ring; the consumer hands them back through a second SPSC ring that acts as the pool. Show that the pipeline allocates nothing per message on either thread.
