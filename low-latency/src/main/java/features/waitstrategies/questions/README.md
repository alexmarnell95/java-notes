# Wait strategies and threads: practice questions

Up to 10 questions, from very easy ("just define it") to medium ("use it to do this"). Later questions may build on earlier answers.
- Model answers: [`answers/`](answers/), one class per question (`Q1.java`, `Q2.java`, ...). Facts worth memorising are listed under **Remember**.
- My attempts: [`attempts/`](attempts/), with matching names, written before looking at the answers

Do [memory model](../../memorymodel/questions/README.md) and [measuring latency](../../latencymeasurement/questions/README.md) first. [Agrona](../../../../../../../libraries/src/main/java/agrona/questions/README.md) Q6 and the [Disruptor](../../../../../../../libraries/src/main/java/disruptor/questions/README.md) Q4 show libraries' versions of these strategies. Here you build them yourself. Windows note: parking and sleeping are rounded up to the OS timer tick (15.6 ms by default, often 1 ms if another program has asked for a faster timer), which makes the parking strategies look much worse than on Linux.

| # | Topic | Difficulty | Builds on |
|---|---|---|---|
| 1 | Four ways to wait: spin, yield, park, sleep | Easy | [memory model](../../memorymodel/questions/README.md) Q2 |
| 2 | How long does "park for 1 µs" really take? | Easy | Q1 |
| 3 | A backoff strategy: spin, then yield, then park | Medium | Q1, Q2 |
| 4 | Threads and cores: when spinning goes wrong | Medium | Q1 |
| 5 | Putting it together: latency vs CPU at a low message rate | Medium | Q3, Q4 |

---

## Q1: Four ways to wait: spin, yield, park, sleep
A responder thread waits for a "ping" and answers with a "pong". Implement its wait with busy-spinning (`Thread.onSpinWait`), `Thread.yield`, `LockSupport.park` with an `unpark` from the sender, and `Thread.sleep(1)`. Measure the round-trip time and the responder's CPU use for each. What does `onSpinWait` do?

## Q2: How long does "park for 1 µs" really take?
*Builds on Q1.*
Measure how long `LockSupport.parkNanos` and `Thread.sleep` actually take when asked for 1 µs, 10 µs, 100 µs and 1 ms. Explain the results.

## Q3: A backoff strategy: spin, then yield, then park
*Builds on Q1 and Q2.*
Write an `IdleStrategy` interface with `idle(int workCount)`, and a backoff implementation that spins for a while, then yields, then parks for longer and longer. Why do Agrona and Aeron use this as their default?

## Q4: Threads and cores: when spinning goes wrong
*Builds on Q1.*
Run Q1's busy-spinning ping-pong on its own, and then alongside as many extra spinning threads as there are CPU cores. What happens to the round-trip time, and why? What are thread pinning (affinity) and core isolation, and how do you get them from Java?

## Q5: Putting it together: latency vs CPU at a low message rate
*Builds on Q3 and Q4.*
Wait 1 ms after each answer before sending the next ping (instead of sending back to back), and measure round-trip percentiles and responder CPU for busy-spin, backoff and blocking. Which would you pick for a trading engine's main loop, a logging thread and a monitoring thread?
