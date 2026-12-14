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
Start a thread in three ways:
- by extending `Thread`
- by passing a `Runnable` to `new Thread(...)`
- with a lambda

Print the current thread's name from each. What's the difference between calling `start()` and calling `run()`? Which way of creating a thread is preferred, and why?

## Q2: Thread states
*Builds on Q1.*
List the six states a `Thread` can be in. Write a program that shows a thread in `NEW`, `RUNNABLE` (or `TIMED_WAITING`) and `TERMINATED` using `getState()`. What causes `BLOCKED` and `WAITING`?

## Q3: `join` and `sleep`
*Builds on Q1.*
Start three worker threads. Each sleeps for a different random time and then prints that it's done. The main thread must print "all done" only after **all three** have finished. What does `join()` guarantee besides waiting?

## Q4: A race condition
*Builds on Q3.*
Two threads each increment a shared `int` counter 100,000 times. Print the final value. Why is it usually less than 200,000? Explain what `count++` really does.

## Q5: `synchronized`
*Builds on Q4.*
Fix Q4 twice: once with a `synchronized` method, and once with a `synchronized` block on a private lock object. What two guarantees does `synchronized` provide?

## Q6: `volatile`
*Builds on Q5.*
- Write a worker thread that loops `while (running)` until another thread sets `running = false`. Explain why it might never stop without `volatile`.
- Then explain why `volatile` would **not** fix Q4's counter.

## Q7: `wait` and `notifyAll`
*Builds on Q5.*
Write a `Mailbox` that holds at most one message:
- `put(message)` waits while the mailbox is full
- `take()` waits while it's empty

Run a producer that sends 5 messages and a consumer that receives them. Why must `wait()` be called in a loop, and inside `synchronized`?

## Q8: Interrupting a thread
*Builds on Q3.*
Write a worker that does work in a loop, with a `sleep` in each iteration, until it's interrupted. The main thread interrupts it after a short time. Handle `InterruptedException` correctly. What does "restore the interrupt flag" mean, and why does it matter?

## Q9: Deadlock
*Builds on Q5.*
Create a deadlock with two threads and two locks, detect it with `ThreadMXBean.findDeadlockedThreads()`, then fix it. Your program must still finish. What are the four conditions for a deadlock, and which one does your fix break?

## Q10: Virtual threads
*Builds on Q1 and Q3.*
Run 10,000 tasks that each sleep for 100 ms:
- with `Executors.newVirtualThreadPerTaskExecutor()`
- with a fixed pool of 100 platform threads

Compare the times, and explain the difference. When should you use virtual threads, and when won't they help?
