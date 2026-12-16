# Low latency

How to write Java whose response time is fast **and predictable**: the memory model, CPU caches, the JIT, the GC, and the lock-free and allocation-free structures built on them. It has two areas, each with its own detailed priority table:
- [Features](src/main/java/features/README.md): JVM and hardware behaviour (10 topics)
- [Algorithms](src/main/java/algorithms/README.md): lock-free and allocation-free structures you build yourself (6 topics)

**Before starting**, finish core [threading](../core/src/main/java/features/threading/notes/README.md), [concurrency](../core/src/main/java/features/concurrency/notes/README.md) and the [JVM](../core/src/main/java/features/jvm/notes/README.md).

Built with a Java 21 toolchain. Answers that need JVM flags restart themselves in a child JVM (`support/Jvm`), and the benchmarks use JMH through `support/Bench`. Timings in the comments were measured on a 6-core Windows machine, so expect different numbers on yours.

## Suggested route through both
Work through the stages in order (F = features, A = algorithms, by each area's own priority number). The last column shows the [libraries](../libraries/README.md) that fit each stage.

| Stage | Features | Algorithms | Libraries alongside | Done |
|---|---|---|---|---|
| 1. Threads and memory | F1 [memory model](src/main/java/features/memorymodel/notes/README.md), F2 [VarHandles](src/main/java/features/varhandles/notes/README.md) | | | |
| 2. The hardware | F3 [CPU caches](src/main/java/features/cpucaches/notes/README.md), F4 [false sharing](src/main/java/features/falsesharing/notes/README.md) | | | |
| 3. Measuring | F5 [measuring latency](src/main/java/features/latencymeasurement/notes/README.md), F6 [JIT](src/main/java/features/jit/notes/README.md) | | [JMH](../libraries/src/main/java/jmh/notes/README.md), [HdrHistogram](../libraries/src/main/java/hdrhistogram/notes/README.md) | |
| 4. Lock-free structures | | A1 [ring buffer](src/main/java/algorithms/ringbuffer/notes/README.md), A2 [lock-free stack](src/main/java/algorithms/lockfreestack/notes/README.md), A3 [MPSC queue](src/main/java/algorithms/mpscqueue/notes/README.md) | [Disruptor](../libraries/src/main/java/disruptor/notes/README.md) | |
| 5. No garbage | F7 [garbage-free code](src/main/java/features/garbagefree/notes/README.md), F8 [GC tuning](src/main/java/features/gctuning/notes/README.md) | A4 [object pool](src/main/java/algorithms/objectpool/notes/README.md), A5 [primitive map](src/main/java/algorithms/primitivemap/notes/README.md) | [Agrona](../libraries/src/main/java/agrona/notes/README.md) | |
| 6. Off the heap | F9 [off-heap memory](src/main/java/features/offheap/notes/README.md) | A6 [flyweight codec](src/main/java/algorithms/flyweightcodec/notes/README.md) | [SBE](../libraries/src/main/java/sbe/notes/README.md), [Chronicle Queue](../libraries/src/main/java/chroniclequeue/notes/README.md), [Chronicle Map](../libraries/src/main/java/chroniclemap/notes/README.md) | |
| 7. Threads and cores | F10 [wait strategies](src/main/java/features/waitstrategies/notes/README.md) | | [Aeron](../libraries/src/main/java/aeron/notes/README.md) | |
