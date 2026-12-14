# Low-latency Java: features

This folder covers the JVM and hardware behaviour that low-latency code relies on. Things you build yourself are in [`../algorithms/`](../algorithms/), and third-party tools are in the [`libraries`](../../../../../libraries/src/main/java/README.md) module.

Topics use the same layout as [core features](../../../../../core/src/main/java/features/README.md): `examples/`, `questions/` (with `answers/` and `attempts/`) and `notes/`. Packages follow the folders, e.g. `package features.memorymodel.examples;`.

Before starting, finish core [threading](../../../../../core/src/main/java/features/threading/notes/README.md), [concurrency](../../../../../core/src/main/java/features/concurrency/notes/README.md) and [JVM](../../../../../core/src/main/java/features/jvm/notes/README.md).

## Priority order
| # | Topic | Why at this point | Done |
|---|---|---|---|
| 1 | [Java Memory Model](memorymodel/notes/README.md) | The rules for what one thread can see of another's writes. Everything lock-free depends on it. | |
| 2 | [VarHandles](varhandles/notes/README.md) | Using the memory model directly: acquire/release, opaque, compare-and-set. | |
| 3 | [CPU caches](cpucaches/notes/README.md) | Why memory layout and access patterns dominate performance. | |
| 4 | [False sharing](falsesharing/notes/README.md) | The most common way cache lines hurt concurrent code. Builds on 3. | |
| 5 | [Measuring latency](latencymeasurement/notes/README.md) | You can't improve what you can't measure correctly: percentiles and coordinated omission. | |
| 6 | [JIT compilation](jit/notes/README.md) | Warm-up, inlining and escape analysis explain many benchmark surprises. | |
| 7 | [Garbage-free code](garbagefree/notes/README.md) | Removing allocation from the hot path so the GC has nothing to do. | |
| 8 | [GC for low latency](gctuning/notes/README.md) | When some allocation is unavoidable: choosing and tuning a collector. | |
| 9 | [Off-heap memory](offheap/notes/README.md) | Memory the GC never sees, and the basis of Agrona, Chronicle and Aeron. | |
| 10 | [Wait strategies and threads](waitstrategies/notes/README.md) | Trading CPU for latency: busy-spin vs park, and pinning threads to cores. | |
