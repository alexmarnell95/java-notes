# Agrona: practice questions

Up to 10 questions, from very easy ("just define it") to medium ("use it to do this"). Later questions may build on earlier answers.
- Model answers: [`answers/`](answers/), one class per question (`Q1.java`, `Q2.java`, ...). Facts worth memorising are listed under **Remember**.
- My attempts: [`attempts/`](attempts/), with matching names, written before looking at the answers

Agrona uses JDK internals, so on Java 17+ it needs `--add-exports=java.base/jdk.internal.misc=ALL-UNNAMED`. Each `main` restarts itself with that flag (see [`support.JvmFlags`](../../support/JvmFlags.java)). In a real app, put it in the start-up script.

| # | Topic | Difficulty | Builds on |
|---|---|---|---|
| 1 | What Agrona is, and `UnsafeBuffer` | Very easy | |
| 2 | Encoding a message into a buffer (the flyweight pattern) | Easy–medium | Q1 |
| 3 | Primitive collections: no boxing, no garbage | Easy | [JMH Q5](../../jmh/questions/README.md) |
| 4 | Concurrent queues between threads | Medium | [concurrency](../../../../../../core/src/main/java/features/concurrency/questions/README.md) |
| 5 | Ring buffers for binary messages | Medium | Q2, Q4 |
| 6 | Idle strategies and `Agent`s | Medium | Q4 |
| 7 | Putting it together: an order-processing agent | Medium | Q3, Q5, Q6 |

---

## Q1: What Agrona is, and `UnsafeBuffer`
What is Agrona, and who uses it? Wrap a `byte[]` and a direct `ByteBuffer` in an `UnsafeBuffer`, and read and write primitives at given offsets. How is it different from `ByteBuffer`? What byte order does it use?

## Q2: Encoding a message into a buffer (the flyweight pattern)
*Builds on Q1.*
Define a fixed binary layout for an `Order` (id, side, quantity, price, symbol). Write an encoder and a decoder that *wrap* a buffer and read or write fields in place, without creating an object per message. What's a flyweight, and why is it used on the hot path?

## Q3: Primitive collections: no boxing, no garbage
*Builds on [JMH Q5](../../jmh/questions/README.md).*
Count 1,000,000 events by id with a `HashMap<Integer, Integer>` and with Agrona's `Int2IntHashMap`. Measure the bytes allocated by each. What is the `missingValue`? Name some other primitive collections in Agrona.

## Q4: Concurrent queues between threads
*Builds on [concurrency](../../../../../../core/src/main/java/features/concurrency/questions/README.md).*
Pass 1,000,000 messages from a producer thread to a consumer thread with a `OneToOneConcurrentArrayQueue`. What do "one to one" and "many to one" mean, and why do they matter? What happens when the queue is full or empty? Use `drain` to process in batches.

## Q5: Ring buffers for binary messages
*Builds on Q2 and Q4.*
Send variable-length binary messages from two producer threads to one consumer through a `ManyToOneRingBuffer`. How is the buffer sized? What's a message type id? Use `tryClaim` and `commit` to write a message directly into the ring buffer.

## Q6: Idle strategies and `Agent`s
*Builds on Q4.*
What's an `Agent` and an `AgentRunner`? Compare the idle strategies (busy spin, yielding, backoff, sleeping) in latency and CPU use. Run an agent that polls a queue, and shut it down cleanly.

## Q7: Putting it together: an order-processing agent
*Builds on Q3, Q5 and Q6.*
Two producer threads write encoded orders into a ring buffer. A single agent reads them, keeps the net position per account in a primitive map, and counts the orders. Print the positions at the end, and check them.
