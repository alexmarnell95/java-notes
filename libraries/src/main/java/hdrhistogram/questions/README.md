# HdrHistogram: practice questions

Up to 10 questions, from very easy ("just define it") to medium ("use it to do this"). Later questions may build on earlier answers.
- Model answers: [`answers/`](answers/), one class per question (`Q1.java`, `Q2.java`, ...). Facts worth memorising are listed under **Remember**.
- My attempts: [`attempts/`](attempts/), with matching names, written before looking at the answers

| # | Topic | Difficulty | Builds on |
|---|---|---|---|
| 1 | Recording latencies and reading percentiles | Very easy | [JMH Q2](../../jmh/questions/README.md) |
| 2 | Range, precision and memory | Easy | Q1 |
| 3 | Coordinated omission | Medium | Q1 |
| 4 | Recording from many threads with `Recorder` | Medium | Q2, [concurrency](../../../../../../core/src/main/java/features/concurrency/questions/README.md) |
| 5 | Putting it together: a latency test harness | Medium | Q3, Q4 |

---

## Q1: Recording latencies and reading percentiles
What is a histogram, and why use one for latency instead of keeping every value or just an average? Record 10,000 simulated latencies and print the mean, p50, p90, p99, p99.9 and max.

## Q2: Range, precision and memory
*Builds on Q1.*
What do `highestTrackableValue` and `numberOfSignificantValueDigits` mean? Show how precise a recorded value is with 2 and with 3 significant digits. How much memory does a histogram use, and why does it stay the same however many values you record? Print the full percentile distribution.

## Q3: Coordinated omission
*Builds on Q1.*
A load tester sends a request every millisecond, but waits for each response before sending the next. The server stalls for 200 ms. Simulate it, and compare the naive percentiles with the corrected ones. Fix it in two ways: by measuring from the *intended* start time, and with `recordValueWithExpectedInterval`.

## Q4: Recording from many threads with `Recorder`
*Builds on Q2 and [concurrency](../../../../../../core/src/main/java/features/concurrency/questions/README.md).*
Several worker threads record latencies while a reporter thread prints percentiles every 200 ms. Why can't the workers share a plain `Histogram`? Use a `Recorder` and its interval histograms, and add the intervals into a total.

## Q5: Putting it together: a latency test harness
*Builds on Q3 and Q4.*
Write a small harness that runs an operation at a fixed rate, warms up first, records latency from the intended start time, and prints a percentile report. Use it to show what happens to latency as the request rate approaches, and then exceeds, what the system can handle.
