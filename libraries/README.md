# Libraries

One topic per third-party library. The [detailed priority table](src/main/java/README.md) explains each library's place, and how to run the answers (Java 21, JVM flags, JMH, the SBE code generator).

## Suggested route
Each stage says which parts of [core](../core/README.md) or [low latency](../low-latency/README.md) to finish first. The numbers are the detailed table's priority numbers.

| Stage | Libraries | Do first | Done |
|---|---|---|---|
| 1. Testing | 1 [JUnit](src/main/java/junit/notes/README.md), 2 [Mockito](src/main/java/mockito/notes/README.md) | Core stage 1 (the language) | |
| 2. Everyday application code | 3 [Log4j](src/main/java/log4j/notes/README.md), 4 [Jackson](src/main/java/jackson/notes/README.md), 5 [Spring](src/main/java/spring/notes/README.md) | Core collections; core reflection before Spring | |
| 3. Measuring performance | 6 [JMH](src/main/java/jmh/notes/README.md), 7 [HdrHistogram](src/main/java/hdrhistogram/notes/README.md) | Core JVM; best alongside low latency stage 3 | |
| 4. Low-latency building blocks | 8 [Agrona](src/main/java/agrona/notes/README.md), 9 [Disruptor](src/main/java/disruptor/notes/README.md) | Low latency stages 4–5 (your own ring buffer and garbage-free code) | |
| 5. Persistence and encoding | 10 [Chronicle Queue](src/main/java/chroniclequeue/notes/README.md), 11 [Chronicle Map](src/main/java/chroniclemap/notes/README.md), 12 [SBE](src/main/java/sbe/notes/README.md) | Low latency stage 6 (off-heap and your flyweight codec) | |
| 6. Messaging and networking | 13 [Aeron](src/main/java/aeron/notes/README.md), 14 [Netty](src/main/java/netty/notes/README.md) | Core networking; Aeron after Agrona and SBE | |
