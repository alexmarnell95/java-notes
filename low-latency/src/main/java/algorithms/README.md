# Low-latency Java: algorithms

This folder covers lock-free and allocation-free structures you **build yourself**, using the [features](../features/README.md) in this module. Same topic layout as everywhere else. Packages follow the folders, e.g. `package algorithms.ringbuffer.examples;`.

Start once you've done the memory model, VarHandles and false sharing in [features](../features/README.md).

## Priority order
| # | Topic | Why at this point | Done |
|---|---|---|---|
| 1 | [Ring buffer (SPSC)](ringbuffer/notes/README.md) | The core low-latency structure. Only needs acquire/release, with no compare-and-set. | |
| 2 | [Lock-free stack](lockfreestack/notes/README.md) | The simplest compare-and-set structure, and an introduction to the ABA problem. | |
| 3 | [MPSC queue](mpscqueue/notes/README.md) | Several producers means compare-and-set on the tail. Builds on 1 and 2. | |
| 4 | [Object pool](objectpool/notes/README.md) | Reuse instead of allocating: the simplest garbage-free technique. | |
| 5 | [Primitive hash map](primitivemap/notes/README.md) | Open addressing with no boxing. Compare with core's [hash map](../../../../../core/src/main/java/algorithms/hashmap/notes/README.md). | |
| 6 | [Flyweight codec](flyweightcodec/notes/README.md) | Reading and writing messages in place in a buffer. Leads into SBE and Aeron. | |
