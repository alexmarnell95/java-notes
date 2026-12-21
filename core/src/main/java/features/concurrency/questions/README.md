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
Run 5 tasks on `Executors.newFixedThreadPool(2)`. Each task prints its number and the name of the thread running it. Shut the pool down properly: `shutdown()`, then `awaitTermination(...)`.

Why use an executor instead of creating a `Thread` for each task? What's the difference between `shutdown()` and `shutdownNow()`?

## Q2: `Callable` and `Future`
*Builds on Q1.*
Write:
```java
static Callable<Integer> sum(int from, int to)    // a task that adds up the numbers from..to (inclusive)
```
- Submit `sum(1, 100)`, `sum(101, 200)` and `sum(201, 300)`, and add up their results with `Future.get()` (expected: 45,150).
- Submit a slow task (one that sleeps 5 seconds), and call `get(100, TimeUnit.MILLISECONDS)` on it: catch the `TimeoutException`.
- Then `cancel(true)` it, and print `isCancelled()`.

How is a `Callable` different from a `Runnable`?

## Q3: Atomic variables
- Fix threading Q4's race condition with an `AtomicInteger` and `incrementAndGet()`: two threads, 100,000 increments each, 200,000 at the end.
- Then write an "update the maximum seen so far" method using a `compareAndSet` loop:
  ```java
  static final AtomicInteger MAX = new AtomicInteger(Integer.MIN_VALUE);
  static void recordValue(int value)    // sets MAX to value if value is bigger; safe from many threads
  ```
  Call it from 4 threads with random values, and check the result against the largest value you passed.

When would you choose `LongAdder` instead?

## Q4: `ConcurrentHashMap`
*Builds on Q1 and Q3.*
Write a method that counts words from 8 threads into the map it's given:
```java
static Map<String, Integer> count(Map<String, Integer> map, boolean atomic)
// each of 8 threads counts the words [a, b, a, c, a, b] 10,000 times into `map`
// atomic = false: map.put(w, map.getOrDefault(w, 0) + 1)
// atomic = true:  map.merge(w, 1, Integer::sum)
```
Call it with a new `ConcurrentHashMap` both ways. The correct answer is `a=240000, b=160000, c=80000`. Why is the non-atomic version wrong, even on a `ConcurrentHashMap`? Why not use `Collections.synchronizedMap` or a plain `HashMap`?

## Q5: `ReentrantLock` and `ReadWriteLock`
- Protect a bank transfer with locks, giving up instead of waiting for ever:
  ```java
  static final class Account {
      private final Lock lock = new ReentrantLock();
      private long balance;
      Account(long balance)
      boolean transferTo(Account target, long amount) throws InterruptedException
      // tryLock(100 ms) on this account, then on the target; false if either lock isn't free in time,
      // or the balance is too low; always unlock in finally
  }
  ```
  Run transfers in both directions from two threads at once, and show the total money is unchanged.
- Then build a cache that many threads read and few write:
  ```java
  static final class ReadMostlyCache {      // a HashMap guarded by a ReentrantReadWriteLock
      String get(String key)                // takes the read lock
      void put(String key, String value)    // takes the write lock
  }
  ```

What does `ReentrantLock` offer that `synchronized` doesn't?

## Q6: `BlockingQueue`: producer and consumer
*Builds on Q1.*
Rewrite threading Q7's mailbox with an `ArrayBlockingQueue<String>` of capacity 2:
- two producers, each putting 3 messages (e.g. `"p1-1"`)
- one consumer that takes and prints messages until it receives a "poison pill": `private static final String POISON_PILL = "__STOP__";`
- `main` waits for both producers to finish, then puts the poison pill

What's the difference between `put`/`take` and `offer`/`poll`?

## Q7: `CountDownLatch` and `Semaphore`
*Builds on Q1.*
- Use a `CountDownLatch(3)` so the main thread waits until 3 services (`"database"`, `"cache"`, `"web"`) have "started". Each service starts on its own thread, sleeps a little, prints that it's up and counts down. `main` then prints "all services up".
- Use a `Semaphore(2)` so that at most 2 of 6 tasks use a "connection" (a 100 ms sleep) at the same time. Track the number of tasks using it at once with an `AtomicInteger`, and print it as each task starts: it should never exceed 2.

## Q8: `CompletableFuture`
*Builds on Q2.*
Simulate fetching a product price and an exchange rate in parallel:
```java
static CompletableFuture<Double> fetchPrice(String product)    // after 100 ms: 19.99, or fails if product is "unknown"
static CompletableFuture<Double> fetchRate(String currency)    // after 150 ms: 1.17 for "EUR", otherwise 1.0
static void sleep(long ms)                                      // Thread.sleep without the checked exception
```
- combine a price and a rate with `thenCombine` (price × rate)
- format the result with `thenApply`, e.g. `"EUR 23.39"`
- recover from a failure (`fetchPrice("unknown")`) with `exceptionally`
- start several price fetches and wait for all of them with `allOf`

## Q9: `ScheduledExecutorService`
*Builds on Q1.*
Using `Executors.newScheduledThreadPool(1)`:
- run a task once after a 50 ms delay (`schedule`)
- run a "heartbeat" task every 100 ms (`scheduleAtFixedRate`), then stop it after about half a second by cancelling its `ScheduledFuture`

Shut the scheduler down at the end. What's the difference between `scheduleAtFixedRate` and `scheduleWithFixedDelay`?

## Q10: Putting it together: a rate-limited fetcher
*Builds on Q4, Q7 and Q8.*
"Fetch" 10 URLs: `https://example.com/page1` to `page8`, plus `.../broken` and `.../slow`.
```java
static String fetch(String url) throws InterruptedException
// holds a permit from a Semaphore(3) while it works; sleeps 50-150 ms (2 seconds for "slow");
// throws IllegalStateException("HTTP 500 from <url>") for "broken"; otherwise returns "<html>url</html>"
```
- Run every fetch as a `CompletableFuture` on `Executors.newVirtualThreadPerTaskExecutor()`.
- Allow at most 3 fetches at once (the `Semaphore`), and prove it: record the highest number running at once.
- Give each fetch a 500 ms time limit (`orTimeout`).
- Store successes in a `ConcurrentHashMap<String, String>` and failures (URL → reason) in another, using `handle`.
- Wait for all of them with `allOf`, then print how many pages were fetched, the maximum concurrency, and each failure.
