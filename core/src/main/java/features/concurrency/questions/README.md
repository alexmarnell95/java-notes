# Concurrency: practice questions

Up to 10 questions, from very easy ("just define it") to medium ("use it to do this"). Later questions may build on earlier answers.
- Model answers: [`answers/`](answers/), one class per question (`Q1.java`, `Q2.java`, ...). Facts worth memorising are listed under **Remember**.
- My attempts: [`attempts/`](attempts/), with matching names, written before looking at the answers

Do [threading](../../threading/questions/README.md) first. These questions replace its raw threads, `synchronized` and `wait`/`notify` with the `java.util.concurrent` tools you'd use in real code.

| # | Topic | Difficulty | Builds on |
|---|---|---|---|
| 1 | `ExecutorService` | Very easy | |
| 2 | `Callable` and `Future` | Easy | Q1 |
| 3 | Atomic variables | Easy | |
| 4 | `ConcurrentHashMap` | Easy–medium | Q1, Q3 |
| 5 | `ReentrantLock` and `ReadWriteLock` | Medium | |
| 6 | `BlockingQueue`: producer and consumer | Medium | Q1 |
| 7 | `CountDownLatch` and `Semaphore` | Medium | Q1 |
| 8 | `CompletableFuture` | Medium | Q2 |
| 9 | `ScheduledExecutorService` | Easy–medium | Q1 |
| 10 | Putting it together: a rate-limited fetcher | Medium | Q4, Q7, Q8 |

---

## Q1: `ExecutorService`
Run 5 tasks on a fixed pool of 2 threads, printing which thread runs each one. Shut the pool down properly. Why use an executor instead of creating a `Thread` for each task? What's the difference between `shutdown()` and `shutdownNow()`?

## Q2: `Callable` and `Future`
*Builds on Q1.*
Submit three `Callable<Integer>` tasks that each compute a sum, and add up their results using `Future.get()`. Then:
- submit a slow task, and use `get` with a timeout
- cancel it

How is a `Callable` different from a `Runnable`?

## Q3: Atomic variables
Fix threading Q4's race condition with an `AtomicInteger`. Then use `compareAndSet` to write an "update the maximum seen so far" method. When would you choose `LongAdder` instead?

## Q4: `ConcurrentHashMap`
*Builds on Q1 and Q3.*
Count words from several threads into one map. Show why `map.put(w, map.get(w) + 1)` is wrong even on a `ConcurrentHashMap`, and fix it with `merge`. Why not use `Collections.synchronizedMap` or a plain `HashMap`?

## Q5: `ReentrantLock` and `ReadWriteLock`
- Use a `ReentrantLock` to protect a bank transfer, with `tryLock(timeout)` so a thread gives up instead of waiting for ever.
- Then build a cache that many threads read and few write, using a `ReentrantReadWriteLock`.

What does `ReentrantLock` offer that `synchronized` doesn't?

## Q6: `BlockingQueue`: producer and consumer
*Builds on Q1.*
Rewrite threading Q7's mailbox with an `ArrayBlockingQueue`:
- two producers and one consumer
- stop the consumer cleanly with a "poison pill"

What's the difference between `put`/`take` and `offer`/`poll`?

## Q7: `CountDownLatch` and `Semaphore`
*Builds on Q1.*
- Use a `CountDownLatch` so the main thread waits until 3 services have "started" (each started by its own thread).
- Use a `Semaphore` so that at most 2 of 6 tasks use a "connection" at the same time.

## Q8: `CompletableFuture`
*Builds on Q2.*
Simulate fetching a product price and an exchange rate in parallel:
- combine them with `thenCombine`
- format the result with `thenApply`
- recover from a failure with `exceptionally`
- wait for several futures with `allOf`

## Q9: `ScheduledExecutorService`
*Builds on Q1.*
- Run a task once after a delay.
- Run a "heartbeat" task every 100 ms, then stop it after half a second.

What's the difference between `scheduleAtFixedRate` and `scheduleWithFixedDelay`?

## Q10: Putting it together: a rate-limited fetcher
*Builds on Q4, Q7 and Q8.*
"Fetch" 10 URLs (simulated with a random sleep, and one that fails) using `CompletableFuture`s on a virtual-thread executor:
- allow at most 3 fetches at once (`Semaphore`)
- give each fetch a time limit
- store successes in a `ConcurrentHashMap`
- report the failures
