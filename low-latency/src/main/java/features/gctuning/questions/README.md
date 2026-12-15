# GC for low latency: practice questions

Up to 10 questions, from very easy ("just define it") to medium ("use it to do this"). Later questions may build on earlier answers.
- Model answers: [`answers/`](answers/), one class per question (`Q1.java`, `Q2.java`, ...). Facts worth memorising are listed under **Remember**.
- My attempts: [`attempts/`](attempts/), with matching names, written before looking at the answers

Do [garbage-free code](../../garbagefree/questions/README.md) and core [JVM](../../../../../../../core/src/main/java/features/jvm/questions/README.md) first. These answers start child JVMs with different GC flags (via `support.Jvm`), so each takes a few seconds. Collector names and flags are for Java 21.

| # | Topic | Difficulty | Builds on |
|---|---|---|---|
| 1 | The collectors, and choosing one | Easy | core [JVM](../../../../../../../core/src/main/java/features/jvm/questions/README.md) |
| 2 | Reading a GC log | Easy–medium | Q1 |
| 3 | Heap sizing: `-Xms`, `-Xmx` and `AlwaysPreTouch` | Medium | Q2 |
| 4 | Comparing pause times: G1, Parallel, ZGC and Shenandoah | Medium | Q1, [latency measurement](../../latencymeasurement/questions/README.md) Q4 |
| 5 | Putting it together: the best GC tuning is less garbage | Medium | Q4, [garbage-free](../../garbagefree/questions/README.md) |

---

## Q1: The collectors, and choosing one
Which garbage collectors does Java 21 have? What is each one designed for, and which is the default? Start a JVM with each and show which one is in use.

## Q2: Reading a GC log
*Builds on Q1.*
Run an allocating program with `-Xlog:gc` and explain a young-collection line. What do `-Xlog:gc*` and `-Xlog:safepoint` add? Where should GC logs go in production?

## Q3: Heap sizing: `-Xms`, `-Xmx` and `AlwaysPreTouch`
*Builds on Q2.*
Why do low-latency services set `-Xms` equal to `-Xmx`? What does `-XX:+AlwaysPreTouch` do, and what does it cost at start-up? Measure the cost of first touching new memory.

## Q4: Comparing pause times: G1, Parallel, ZGC and Shenandoah
*Builds on Q1 and [latency measurement](../../latencymeasurement/questions/README.md) Q4.*
Run the same garbage-churning workload with a hiccup meter under each collector. Compare the worst stalls. What do the low-pause collectors cost in return?

## Q5: Putting it together: the best GC tuning is less garbage
*Builds on Q4 and [garbage-free](../../garbagefree/questions/README.md).*
Run the hiccup meter under G1 with an allocating workload and with a garbage-free one doing the same work. Then write a short checklist for GC settings in a low-latency service.
