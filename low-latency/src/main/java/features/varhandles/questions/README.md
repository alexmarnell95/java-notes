# VarHandles: practice questions

Up to 10 questions, from very easy ("just define it") to medium ("use it to do this"). Later questions may build on earlier answers.
- Model answers: [`answers/`](answers/), one class per question (`Q1.java`, `Q2.java`, ...). Facts worth memorising are listed under **Remember**.
- My attempts: [`attempts/`](attempts/), with matching names, written before looking at the answers

Do the [memory model](../../memorymodel/questions/README.md) questions first. A VarHandle (Java 9+) is a typed reference to a field or array element. Its methods read and write it with a chosen strength of memory ordering. It replaced most uses of `sun.misc.Unsafe` and `AtomicXxxFieldUpdater`.

| # | Topic | Difficulty | Builds on |
|---|---|---|---|
| 1 | Creating a VarHandle for a field and an array | Very easy | |
| 2 | The access modes: plain, opaque, acquire/release, volatile | Easy | Q1, [memory model](../../memorymodel/questions/README.md) |
| 3 | Atomic updates: `compareAndSet`, `getAndAdd` and friends | Easy | Q1 |
| 4 | Release/acquire for a lock-free hand-off | Medium | Q2 |
| 5 | What the weaker modes cost and save: a benchmark | Medium | Q2, Q3 |
| 6 | Putting it together: a single-writer sequence counter | Medium | Q3, Q4, Q5 |

---

## Q1: Creating a VarHandle for a field and an array
Create VarHandles for an `int` field (instance and static) and for the elements of a `long[]`. Read and write through them. Why should a VarHandle be `static final`?

## Q2: The access modes: plain, opaque, acquire/release, volatile
*Builds on Q1 and the [memory model](../../memorymodel/questions/README.md).*
List the four access modes from weakest to strongest, and what each one guarantees. Which one does a `volatile` field use? When would you pick each?

## Q3: Atomic updates: `compareAndSet`, `getAndAdd` and friends
*Builds on Q1.*
Use a VarHandle to make a plain `long` field an atomic counter, and to set a field only if it's still `null`. What do `compareAndExchange` and `weakCompareAndSet` add? Why use a VarHandle instead of an `AtomicLong` field?

## Q4: Release/acquire for a lock-free hand-off
*Builds on Q2.*
Redo the memory model's "plain writes, then a volatile flag" hand-off using `setRelease` and `getAcquire` instead of `volatile`. Explain why it's still correct, and what ordering it gives up.

## Q5: What the weaker modes cost and save: a benchmark
*Builds on Q2 and Q3.*
Use JMH to compare a plain write, `setOpaque`, `setRelease`, a `volatile` write and `getAndAdd`. Which ones cost noticeably more, and why?

## Q6: Putting it together: a single-writer sequence counter
*Builds on Q3, Q4 and Q5.*
Build a `Sequence` with one writer thread and many readers: the writer publishes progress with `setRelease`, and readers use `getAcquire`. Show it's correct, and benchmark it against `AtomicLong.incrementAndGet`. This is the idea behind the Disruptor's `Sequence`.
