# False sharing: practice questions

Up to 10 questions, from very easy ("just define it") to medium ("use it to do this"). Later questions may build on earlier answers.
- Model answers: [`answers/`](answers/), one class per question (`Q1.java`, `Q2.java`, ...). Facts worth memorising are listed under **Remember**.
- My attempts: [`attempts/`](attempts/), with matching names, written before looking at the answers

Do [CPU caches](../../cpucaches/questions/README.md) and [VarHandles](../../varhandles/questions/README.md) first. The timings need at least 2 free CPU cores. They vary between runs, but the gaps are large.

| # | Topic | Difficulty | Builds on |
|---|---|---|---|
| 1 | What false sharing is | Easy | [CPU caches](../../cpucaches/questions/README.md) |
| 2 | Padding fields, and why the JVM makes it tricky | Medium | Q1 |
| 3 | `@Contended` | Easy–medium | Q2 |
| 4 | False sharing in arrays: per-thread counters | Easy–medium | Q1 |
| 5 | True sharing vs false sharing vs no sharing | Medium | Q1, Q4 |
| 6 | Putting it together: padding a producer/consumer hand-off | Medium | Q2, [VarHandles](../../varhandles/questions/README.md) Q4 |

---

## Q1: What false sharing is
Two threads each update their *own* `volatile long` field 100 million times. Time it when both fields are in the same object, and when they're far apart. Explain the difference. What is cache coherence (MESI)?

## Q2: Padding fields, and why the JVM makes it tricky
*Builds on Q1.*
Fix Q1 by padding the fields. Use JOL to show why simply declaring seven `long` fields after the hot field isn't guaranteed to work. Show the class-hierarchy padding trick the Disruptor and Agrona use.

## Q3: `@Contended`
*Builds on Q2.*
Use `@jdk.internal.vm.annotation.Contended` to pad a field. What flags does it need outside the JDK? Where does the JDK use it itself?

## Q4: False sharing in arrays: per-thread counters
*Builds on Q1.*
Four threads each count in their own slot of a shared `long[]`: `counts[threadIndex]`. Why is it slow? Fix it by spreading the slots out.

## Q5: True sharing vs false sharing vs no sharing
*Builds on Q1 and Q4.*
Compare four threads incrementing one shared `AtomicLong`, four adjacent `AtomicLong`-style fields, four padded fields, and a `LongAdder`. Which kind of sharing can padding fix, and which can't it fix?

## Q6: Putting it together: padding a producer/consumer hand-off
*Builds on Q2 and [VarHandles](../../varhandles/questions/README.md) Q4.*
Take a producer/consumer that hands messages through a small array, with a producer sequence and a consumer sequence. Measure its throughput with the two sequences next to each other, then padded apart, then padded with each side caching the other's sequence.
