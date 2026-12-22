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
Run 5 tasks on `Executors.newFixedThreadPool(2)`. Each task prints its number (1 to 5) and the name of the thread running it, e.g. `task 1 on pool-1-thread-1`. Shut the pool down properly: `shutdown()`, then `awaitTermination(...)`.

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
  Call it from 4 threads, numbered `t` = 0 to 3. Each one calls `recordValue((i * 31 + t) % 99_991)` for `i` = 0 to 49,999. `MAX` should end up as 99,990.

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
  Start with `a` holding 100 and `b` holding 50. Transferring 30 from `a` to `b` returns `true` (now 70 and 80); transferring 500 returns `false`, and changes nothing. Then run 1,000 transfers of 1 in each direction from two threads at once, and show the total is still 150 (some transfers may return `false`).
- Then build a cache that many threads read and few write:
  ```java
  static final class ReadMostlyCache {      // a HashMap guarded by a ReentrantReadWriteLock
      String get(String key)                // takes the read lock
      void put(String key, String value)    // takes the write lock
  }
  ```

Put `"greeting"` → `"hello"` in the cache and read it back. A key that isn't there gives `null`.

What does `ReentrantLock` offer that `synchronized` doesn't?

## Q6: `BlockingQueue`: producer and consumer
*Builds on Q1.*
Rewrite threading Q7's mailbox with an `ArrayBlockingQueue<String>` of capacity 2:
- two producers, each putting 3 messages: `"P1-1"` to `"P1-3"`, and `"P2-1"` to `"P2-3"`
- one consumer that takes and prints messages until it receives a "poison pill": `private static final String POISON_PILL = "__STOP__";`
- `main` waits for both producers to finish, then puts the poison pill

What's the difference between `put`/`take` and `offer`/`poll`?

The consumer should print all 6 messages. The two producers' messages may be mixed together, but each producer's own messages stay in order.

## Q7: `CountDownLatch` and `Semaphore`
*Builds on Q1.*
- Use a `CountDownLatch(3)` so the main thread waits until 3 services (`"database"`, `"cache"`, `"web"`) have "started". Each service starts on its own thread, sleeps 50 ms, prints that it's up and counts down. `main` then prints "all services up".
- Use a `Semaphore(2)` so that at most 2 of 6 tasks use a "connection" (a 100 ms sleep) at the same time. Track the number of tasks using it at once with an `AtomicInteger`, and print it as each task starts: it should never exceed 2.

## Q8: `CompletableFuture`
*Builds on Q2.*
Simulate fetching a product price and an exchange rate in parallel:
```java
static CompletableFuture<Double> fetchPrice(String product)    // after 100 ms: 19.99, or fails with IllegalArgumentException("no such product: unknown") if product is "unknown"
static CompletableFuture<Double> fetchRate(String currency)    // after 150 ms: 1.17 for "EUR", otherwise 1.0
static void sleep(long ms)                                      // Thread.sleep without the checked exception
```
- combine `fetchPrice("book")` and `fetchRate("EUR")` with `thenCombine` (price × rate)
- format the result with `thenApply`: `"EUR 23.39"`. Time it: about 150 ms, not 250, because both run at once.
- recover from a failure (`fetchPrice("unknown")`) with `exceptionally`, giving `"fallback: no such product: unknown"` (hint: `getCause()`)
- start `fetchRate` for `"EUR"`, `"USD"` and `"GBP"`, wait for all of them with `allOf`, and print the results as a list: `[1.17, 1.0, 1.0]`

## Q9: `ScheduledExecutorService`
*Builds on Q1.*
Using `Executors.newScheduledThreadPool(1)`:
- run a task that prints `"one-off task"` once, after a 50 ms delay (`schedule`)
- run a task that prints `"heartbeat 1"`, `"heartbeat 2"` and so on, every 100 ms with no initial delay (`scheduleAtFixedRate`), then stop it after about half a second by cancelling its `ScheduledFuture`

Shut the scheduler down at the end. What's the difference between `scheduleAtFixedRate` and `scheduleWithFixedDelay`?

You should see 5 or 6 heartbeats.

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

Expected: 8 pages fetched, a maximum concurrency of 3, and two failures: `broken` (`HTTP 500 from https://example.com/broken`) and `slow` (a `TimeoutException`).
