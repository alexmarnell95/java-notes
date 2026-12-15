# Off-heap memory: practice questions

Up to 10 questions, from very easy ("just define it") to medium ("use it to do this"). Later questions may build on earlier answers.
- Model answers: [`answers/`](answers/), one class per question (`Q1.java`, `Q2.java`, ...). Facts worth memorising are listed under **Remember**.
- My attempts: [`attempts/`](attempts/), with matching names, written before looking at the answers

Do [VarHandles](../../varhandles/questions/README.md) and [GC for low latency](../../gctuning/questions/README.md) first. These answers use Java 21's standard tools: direct `ByteBuffer`s, memory-mapped files and VarHandle views. Java 22 finalised the Foreign Function & Memory API (`MemorySegment`, `Arena`), which is the modern replacement. In Java 21 it's still a preview feature, so it isn't used here. [Agrona](../../../../../../../libraries/src/main/java/agrona/questions/README.md) wraps all of this in a nicer API.

| # | Topic | Difficulty | Builds on |
|---|---|---|---|
| 1 | Heap vs direct buffers | Easy | |
| 2 | Structured data in a buffer: offsets and byte order | Easy | Q1 |
| 3 | Atomic and ordered access off-heap | Medium | Q2, [VarHandles](../../varhandles/questions/README.md) |
| 4 | Memory-mapped files: sharing memory between processes | Medium | Q2, Q3 |
| 5 | Putting it together: big data, no GC cost | Medium | Q1, [GC for low latency](../../gctuning/questions/README.md) |

---

## Q1: Heap vs direct buffers
What's the difference between `ByteBuffer.allocate` and `ByteBuffer.allocateDirect`? Where does direct memory live, how is it freed, and what limits it? Show the `OutOfMemoryError` you get when the limit is reached.

## Q2: Structured data in a buffer: offsets and byte order
*Builds on Q1.*
Store 1,000 fixed-size records (`long id`, `long price`, `int quantity`) in one direct buffer using absolute `getLong`/`putLong` at computed offsets. What byte order does a `ByteBuffer` use by default, and why might you change it?

## Q3: Atomic and ordered access off-heap
*Builds on Q2 and [VarHandles](../../varhandles/questions/README.md).*
Use `MethodHandles.byteBufferViewVarHandle` to do `compareAndSet`, `getAndAdd` and release/acquire on longs inside a direct buffer, from several threads. Why must the offsets be aligned?

## Q4: Memory-mapped files: sharing memory between processes
*Builds on Q2 and Q3.*
Map a file into memory with `FileChannel.map`, and have a second JVM read messages that the first one writes, through the mapping. What happens to the data when both processes exit? How do Chronicle Queue and Aeron use this?

## Q5: Putting it together: big data, no GC cost
*Builds on Q1 and [GC for low latency](../../gctuning/questions/README.md).*
Hold 5 million records as heap objects, then as one off-heap buffer. Compare the time a full GC takes in each case. When is off-heap worth the extra complexity?
