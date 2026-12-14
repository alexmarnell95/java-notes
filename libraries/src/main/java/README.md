# Libraries

This module has one topic per third-party library, each with the usual `examples/`, `questions/` and `notes/` folders. A library's dependency is added to `libraries/build.gradle.kts` when we start its topic. Packages follow the folders, e.g. `package agrona.examples;`.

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
