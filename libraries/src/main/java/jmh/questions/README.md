# JMH: practice questions

Up to 10 questions, from very easy ("just define it") to medium ("use it to do this"). Later questions may build on earlier answers.
- Model answers: [`answers/`](answers/), one class per question (`Q1.java`, `Q2.java`, ...). Facts worth memorising are listed under **Remember**.
- My attempts: [`attempts/`](attempts/), with matching names, written before looking at the answers

Each answer is a benchmark class. Its `main` runs it through [`support.Bench`](../../support/Bench.java), which uses quick settings (about 1.5 seconds per benchmark) and prints a short table. Add `-Dbench.full=true` for trustworthy numbers. Your numbers will differ from the comments: what matters is the *relative* difference.

| # | Topic | Difficulty | Builds on |
|---|---|---|---|
| 1 | Why benchmarking is hard, and a first benchmark | Very easy | [JVM](../../../../../../core/src/main/java/features/jvm/questions/README.md) |
| 2 | Benchmark modes: throughput, average time and percentiles | Easy | Q1 |
| 3 | `@State`, `@Setup` and `@Param` | Easy–medium | Q1 |
| 4 | Dead code, constant folding and `Blackhole` | Medium | Q1 |
| 5 | Measuring allocation with the GC profiler | Medium | Q3 |
| 6 | Multi-threaded benchmarks: `AtomicLong` vs `LongAdder` | Medium | Q3, [concurrency](../../../../../../core/src/main/java/features/concurrency/questions/README.md) |

---

## Q1: Why benchmarking is hard, and a first benchmark
Time the same method ten times in a row with `System.nanoTime`. Why are the first runs slower? List other things that make hand-written timing loops misleading. Then write a JMH benchmark comparing `String.format` with `+` concatenation.

## Q2: Benchmark modes: throughput, average time and percentiles
*Builds on Q1.*
Run one benchmark in `Throughput`, `AverageTime` and `SampleTime` modes. What does each report? Why does low-latency work care about percentiles rather than averages?

## Q3: `@State`, `@Setup` and `@Param`
*Builds on Q1.*
Benchmark summing an `ArrayList` against a `LinkedList`, at 100 and 100,000 elements. Use `@State` for the lists, `@Setup` to build them, and `@Param` for the size. What's the difference between `Scope.Thread` and `Scope.Benchmark`, and between the `@Setup` levels?

## Q4: Dead code, constant folding and `Blackhole`
*Builds on Q1.*
Show that a benchmark which ignores its result, or computes from a constant, measures *nothing*. Fix both by returning the result, using a `Blackhole`, and reading input from a `@State` field.

## Q5: Measuring allocation with the GC profiler
*Builds on Q3.*
Use JMH's GC profiler to measure bytes allocated per operation for:
- string concatenation vs a reused `StringBuilder`
- counting with a `HashMap<Integer, Integer>` vs an `int[]`

Why does allocation matter for latency?

## Q6: Multi-threaded benchmarks: `AtomicLong` vs `LongAdder`
*Builds on Q3 and [concurrency](../../../../../../core/src/main/java/features/concurrency/questions/README.md).*
Benchmark incrementing a shared counter with `synchronized`, `AtomicLong` and `LongAdder`, on 1 thread and on 4 threads. Explain the results. What does contention do?
