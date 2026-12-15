# Libraries

This module has one topic per third-party library, each with the usual `examples/`, `questions/` and `notes/` folders. All the libraries' dependencies are in `libraries/build.gradle.kts`. Packages follow the folders, e.g. `package agrona.examples;`.

## Running the answers
The module targets **Java 21**. Every answer and example has a `main` method you can run from the IDE. A few shared helpers live in [`support/`](support/):
- [`JvmFlags`](support/JvmFlags.java): Agrona, Aeron, SBE and Chronicle need extra JVM flags (`--add-exports`/`--add-opens`), and Mockito works best as a Java agent. Their `main` methods restart themselves in a child JVM with those flags, printing `[restarting in a child JVM with: ...]`. In a real app the flags go in the start-up script, or in Gradle's `jvmArgs`.
- [`TestRunner`](support/TestRunner.java) runs JUnit test classes from a `main` method, so the JUnit and Mockito answers can run like everything else.
- [`Bench`](support/Bench.java) runs JMH benchmarks with quick settings and prints a short table. Add `-Dbench.full=true` for trustworthy numbers.

Logging: [`resources/log4j2.xml`](../resources/log4j2.xml) sends all library logging (Spring, Netty, Chronicle...) through Log4j at WARN, to keep the output readable. The SBE classes are generated from [`resources/sbe/`](../resources/sbe/) by the `generateSbe` Gradle task.

Timings in the answers' comments were measured on a Windows desktop. Yours will differ. The *relative* differences are the point.

## Priority order
Libraries for everyday work come first, then low-latency ones. Start the low-latency ones once you're working through the [low-latency module](../../../../low-latency/src/main/java/features/README.md).

| # | Library | Why at this point | Done |
|---|---|---|---|
| 1 | [JUnit](junit/notes/README.md) | You'll test everything else with it. | |
| 2 | [Mockito](mockito/notes/README.md) | Testing classes in isolation from their dependencies. | |
| 3 | [Log4j](log4j/notes/README.md) | Every real application logs. Also covers the SLF4J facade. | |
| 4 | [Jackson](jackson/notes/README.md) | JSON is everywhere. | |
| 5 | [Spring](spring/notes/README.md) | Dependency injection and Spring Boot. Do core [reflection](../../../../core/src/main/java/features/reflection/notes/README.md) first. | |
| 6 | [JMH](jmh/notes/README.md) | Benchmark correctly before optimising anything. | |
| 7 | [HdrHistogram](hdrhistogram/notes/README.md) | Recording latency percentiles. | |
| 8 | [Agrona](agrona/notes/README.md) | Buffers, primitive collections and queues that the other low-latency libraries build on. | |
| 9 | [LMAX Disruptor](disruptor/notes/README.md) | A production version of the ring buffer you'll have built yourself. | |
| 10 | [Chronicle Queue](chroniclequeue/notes/README.md) | Persisted messaging through memory-mapped files. | |
| 11 | [Chronicle Map](chroniclemap/notes/README.md) | An off-heap map shared between processes. | |
| 12 | [Simple Binary Encoding](sbe/notes/README.md) | Generated flyweight codecs. Compare with your own flyweight codec. | |
| 13 | [Aeron](aeron/notes/README.md) | Low-latency messaging over UDP and shared memory. Uses Agrona and SBE. | |
| 14 | [Netty](netty/notes/README.md) | Asynchronous networking for higher-level protocols. | |
