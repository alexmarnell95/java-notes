# Threading: practice questions

Up to 10 questions, from very easy ("just define it") to medium ("use it to do this"). Later questions may build on earlier answers.
- Model answers: [`answers/`](answers/), one class per question (`Q1.java`, `Q2.java`, ...). Facts worth memorising are listed under **Remember**.
- My attempts: [`attempts/`](attempts/), with matching names, written before looking at the answers

These questions use raw `Thread`s on purpose, to learn the basics. The higher-level tools (executors, locks, atomics) are in [concurrency](../../concurrency/questions/README.md).

| # | Topic | Difficulty | Builds on |
|---|---|---|---|
| 1 | Creating and starting threads | Very easy | |
| 2 | Thread states | Easy | Q1 |
| 3 | `join` and `sleep` | Easy | Q1 |
| 4 | A race condition | Easy–medium | Q3 |
| 5 | `synchronized` | Medium | Q4 |
| 6 | `volatile` | Medium | Q5 |
| 7 | `wait` and `notifyAll` | Medium | Q5 |
| 8 | Interrupting a thread | Medium | Q3 |
| 9 | Deadlock | Medium | Q5 |
| 10 | Virtual threads | Medium | Q1, Q3 |

---

## Q1: Creating and starting threads
Start a thread in three ways, each printing `Thread.currentThread().getName()`:
```java
static final class MyThread extends Thread {      // 1. extend Thread
    @Override public void run()
}
static final class MyTask implements Runnable {   // 2. pass a Runnable to new Thread(new MyTask())
    @Override public void run()
}
// 3. pass a lambda: new Thread(() -> ...)
```
`join()` each one so `main` finishes last. Then call `run()` directly on a fourth thread object: which thread's name does it print?

What's the difference between calling `start()` and calling `run()`? Which way of creating a thread is preferred, and why?

## Q2: Thread states
*Builds on Q1.*
List the six states a `Thread` can be in (as a comment). In `main`, create a thread whose task sleeps for 200 ms, and print its `getState()`:
1. before `start()` (`NEW`)
2. shortly after starting, while it sleeps (`TIMED_WAITING`)
3. after `join()` (`TERMINATED`)

What causes `BLOCKED` and `WAITING`?

## Q3: `join` and `sleep`
*Builds on Q1.*
Start three worker threads. Each sleeps for a random time from 100 to 500 ms (`ThreadLocalRandom.current().nextInt(100, 501)`) and then prints e.g. `worker 2 done after 214 ms`. The main thread must print "all done" only after **all three** have finished. What does `join()` guarantee besides waiting?

## Q4: A race condition
*Builds on Q3.*
Two threads each increment a shared `static int count = 0` 100,000 times with `count++`. Join both, then print e.g. `expected 200000, got 133166` (your number will vary from run to run). Why is it usually less than 200,000? Explain (in a comment) what `count++` really does.

## Q5: `synchronized`
*Builds on Q4.*
Fix Q4 twice, with two counter classes:
```java
static final class SyncMethodCounter {
    synchronized void increment()
    synchronized int get()
}
static final class SyncBlockCounter {
    private final Object lock = new Object();
    void increment()      // synchronized (lock) { ... }
    int get()
}
static void runTwoThreads(Runnable task) throws InterruptedException    // runs task on two threads, waits for both
```
Call `runTwoThreads(() -> { for 100,000 times: counter.increment(); })` for each counter, and check both print 200,000. What two guarantees does `synchronized` provide?

## Q6: `volatile`
*Builds on Q5.*
- Write a worker thread that loops `while (running)`, counting iterations, until `main` sets `running = false` after 100 ms. Declare the flag as `static volatile boolean running = true;`, and print the count after joining the worker. Explain why it might never stop without `volatile`.
- Then explain (in a comment) why `volatile` would **not** fix Q4's counter.

## Q7: `wait` and `notifyAll`
*Builds on Q5.*
Write a mailbox that holds at most one message:
```java
static final class Mailbox {
    private String message;                                         // null when empty
    synchronized void put(String newMessage) throws InterruptedException    // waits while full
    synchronized String take() throws InterruptedException                  // waits while empty
}
```
Run a producer thread that puts `"message 1"` to `"message 5"`, and a consumer thread that takes and prints 5 messages. Why must `wait()` be called in a loop, and inside `synchronized`?

Expected: the consumer prints `message 1` to `message 5`, in order.

## Q8: Interrupting a thread
*Builds on Q3.*
Write a worker that loops `while (!Thread.currentThread().isInterrupted())`, printing "working" and sleeping 50 ms each time. The main thread interrupts it after about 200 ms, then joins it.

Handle `InterruptedException` correctly: catch it, restore the interrupt flag with `Thread.currentThread().interrupt()`, and let the loop end. What does "restore the interrupt flag" mean, and why does it matter?

## Q9: Deadlock
*Builds on Q5.*
Write a helper that makes a thread lock two objects in a given order:
```java
static Thread lockInOrder(String name, Object first, Object second, CountDownLatch bothHoldFirst)
// the thread locks `first`, counts down and waits on the latch (so both threads hold their first lock),
// then locks `second` and prints "<name> got both locks". Make it a daemon thread.
```
1. Start two threads that take locks `A, B` and `B, A`: they deadlock. Detect it with `ManagementFactory.getThreadMXBean().findDeadlockedThreads()` and print how many threads are deadlocked.
2. Fix it with two new threads that take two new locks (C and D) in the **same** order, and show they both finish. (Think about whether the latch still makes sense.)

Your program must still exit. What are the four conditions for a deadlock, and which one does your fix break?

## Q10: Virtual threads
*Builds on Q1 and Q3.*
Write:
```java
static long run(ExecutorService executor, int tasks)    // submits `tasks` tasks that each sleep 100 ms, waits for all; returns ms taken
```
(Hint: `try (executor) { ... }` closes the executor, which waits for every task.) Run 10,000 tasks:
- with `Executors.newVirtualThreadPerTaskExecutor()`
- with `Executors.newFixedThreadPool(100)`

Compare the times, and explain the difference. When should you use virtual threads, and when won't they help?
