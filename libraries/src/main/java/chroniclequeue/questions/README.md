# Chronicle Queue: practice questions

Up to 10 questions, from very easy ("just define it") to medium ("use it to do this"). Later questions may build on earlier answers.
- Model answers: [`answers/`](answers/), one class per question (`Q1.java`, `Q2.java`, ...). Facts worth memorising are listed under **Remember**.
- My attempts: [`attempts/`](attempts/), with matching names, written before looking at the answers

Chronicle needs a set of `--add-opens`/`--add-exports` flags on Java 17+. Each `main` restarts itself with them (see [`support.JvmFlags`](../../support/JvmFlags.java)). The queues are written to a temporary folder, which each answer prints.

| # | Topic | Difficulty | Builds on |
|---|---|---|---|
| 1 | What Chronicle Queue is: writing and reading text | Very easy | |
| 2 | Structured messages with documents | Easy | Q1 |
| 3 | Method writers and readers | Medium | Q2 |
| 4 | Indexes, replay and named tailers | Medium | Q1 |
| 5 | Putting it together: low-latency messaging between threads | Medium | Q3, [HdrHistogram](../../hdrhistogram/questions/README.md) |

---

## Q1: What Chronicle Queue is: writing and reading text
What is Chronicle Queue, and how is it different from an in-memory queue or a message broker like Kafka? Write three text messages with an appender, read them with a tailer, and look at the files it creates. Close the queue, reopen it, and read the messages again.

## Q2: Structured messages with documents
*Builds on Q1.*
Write trade messages with named fields (symbol, quantity, price) using `writeDocument` and `writingDocument()`, and read them back with `readDocument`. Use `dump()` to see what's in the queue.

## Q3: Method writers and readers
*Builds on Q2.*
Define an `OrderEvents` interface with `newOrder` and `cancelOrder` methods. Use a method writer to write calls to the queue, and a method reader to replay them on an implementation. Why is this style popular for event-driven services?

## Q4: Indexes, replay and named tailers
*Builds on Q1.*
- Every message has an index: read one directly with `moveToIndex`.
- Read the queue backwards.
- Use `toEnd` to read only new messages.
- Use a *named tailer* that remembers its position across restarts.

What does the index contain?

## Q5: Putting it together: low-latency messaging between threads
*Builds on Q3 and [HdrHistogram](../../hdrhistogram/questions/README.md).*
One thread writes 100,000 price ticks through a method writer, each stamped with `System.nanoTime()`. Another thread reads them as they arrive. Record the delay of each message in a histogram, and print the percentiles.
