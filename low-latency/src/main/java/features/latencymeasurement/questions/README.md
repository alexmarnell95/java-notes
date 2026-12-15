# Measuring latency: practice questions

Up to 10 questions, from very easy ("just define it") to medium ("use it to do this"). Later questions may build on earlier answers.
- Model answers: [`answers/`](answers/), one class per question (`Q1.java`, `Q2.java`, ...). Facts worth memorising are listed under **Remember**.
- My attempts: [`attempts/`](attempts/), with matching names, written before looking at the answers

These questions cover the JVM and OS side of measuring latency. [HdrHistogram](../../../../../../../libraries/src/main/java/hdrhistogram/questions/README.md) covers recording percentiles, coordinated omission and test harnesses: do it before or after this topic. Windows note: the OS timer ticks every 15.6 ms unless a program asks for more, which shows up in any answer that sleeps.

| # | Topic | Difficulty | Builds on |
|---|---|---|---|
| 1 | Clocks: `currentTimeMillis`, `nanoTime` and `Instant` | Very easy | |
| 2 | Why the average lies: percentiles by hand | Easy | Q1 |
| 3 | Warm-up: the first calls are slow | Easy–medium | Q1 |
| 4 | A hiccup meter: measuring the platform's own stalls | Medium | Q2 |
| 5 | Putting it together: timestamps along a pipeline | Medium | Q2, Q3 |

---

## Q1: Clocks: `currentTimeMillis`, `nanoTime` and `Instant`
What is each of `System.currentTimeMillis()`, `System.nanoTime()` and `Instant.now()` for? Measure how fine-grained each is, and how long a call takes. Which one must you use to time an operation, and why?

## Q2: Why the average lies: percentiles by hand
*Builds on Q1.*
Time 100,000 calls of an operation that is usually fast but occasionally slow. Print the mean, then the p50, p99, p99.9 and max, computed by sorting. What does each tell you? Why do people care about p99 when "only 1% of requests" are that slow?

## Q3: Warm-up: the first calls are slow
*Builds on Q1.*
Time each of the first 10,000 calls to a small method. Show how the time per call changes, and explain the stages (class loading, interpreter, C1, C2). What does that mean for a service's first requests, and for measuring anything?

## Q4: A hiccup meter: measuring the platform's own stalls
*Builds on Q2.*
Write a thread that expects to wake every millisecond, and records how late it actually was. Run it on a quiet JVM, then while another thread churns through lots of garbage. What do the results tell you, and why is this a good first test of any low-latency machine?

## Q5: Putting it together: timestamps along a pipeline
*Builds on Q2 and Q3.*
A message passes through three stages: decode, process and encode. Record a timestamp at each stage for every message, without allocating, and report percentiles per stage and end to end. Why record raw timestamps rather than wrap each stage in its own timer?
