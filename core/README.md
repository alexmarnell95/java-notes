# Core

Core Java that every Java developer should be comfortable with. It has two areas, each with its own detailed priority table, explaining why each topic sits where it does:
- [Features](src/main/java/features/README.md): what Java itself provides (16 topics)
- [Algorithms](src/main/java/algorithms/README.md): data structures and algorithms you build yourself (14 topics)

Built with the Java 27 toolchain (see [`buildSrc`](../buildSrc/)).

## Suggested route through both
Work through the stages in order. Within a stage, the numbers are each area's own priority numbers (F = features, A = algorithms). Algorithms start once you reach collections, then run alongside the features.

| Stage | Features | Algorithms | Done |
|---|---|---|---|
| 1. The language | F1 [OOP](src/main/java/features/oop/notes/README.md), F2 [keywords](src/main/java/features/keywords/notes/README.md), F3 [equals and hashCode](src/main/java/features/equalshashcode/notes/README.md), F4 [exceptions](src/main/java/features/exceptions/notes/README.md), F5 [generics](src/main/java/features/generics/notes/README.md) | | |
| 2. Working with data | F6 [collections](src/main/java/features/collections/notes/README.md) | A1 [searching](src/main/java/algorithms/searching/notes/README.md), A2 [recursion](src/main/java/algorithms/recursion/notes/README.md), A3 [sorting](src/main/java/algorithms/sorting/notes/README.md), A4 [two pointers](src/main/java/algorithms/twopointers/notes/README.md) | |
| 3. Functional and modern Java | F7 [lambdas](src/main/java/features/lambdas/notes/README.md), F8 [streams](src/main/java/features/streams/notes/README.md), F9 [modern Java](src/main/java/features/modernjava/notes/README.md) | A5 [linked list](src/main/java/algorithms/linkedlist/notes/README.md), A6 [stack](src/main/java/algorithms/stack/notes/README.md), A7 [queue](src/main/java/algorithms/queue/notes/README.md), A8 [hash map](src/main/java/algorithms/hashmap/notes/README.md), A9 [LRU cache](src/main/java/algorithms/lrucache/notes/README.md) | |
| 4. Concurrency | F10 [threading](src/main/java/features/threading/notes/README.md), F11 [concurrency](src/main/java/features/concurrency/notes/README.md) | A10 [trees](src/main/java/algorithms/tree/notes/README.md), A11 [trie](src/main/java/algorithms/trie/notes/README.md), A12 [heap](src/main/java/algorithms/heap/notes/README.md) | |
| 5. The outside world | F12 [I/O](src/main/java/features/io/notes/README.md), F13 [properties](src/main/java/features/properties/notes/README.md), F14 [networking](src/main/java/features/networking/notes/README.md) | A13 [graphs](src/main/java/algorithms/graph/notes/README.md), A14 [dynamic programming](src/main/java/algorithms/dynamicprogramming/notes/README.md) | |
| 6. Under the hood | F15 [JVM](src/main/java/features/jvm/notes/README.md), F16 [reflection and annotations](src/main/java/features/reflection/notes/README.md) | | |

## Where next
- After stage 1, you can start the everyday [libraries](../libraries/README.md): JUnit and Mockito, so you can test your attempts.
- After stage 6, move on to [low latency](../low-latency/README.md).
