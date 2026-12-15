# Chronicle Map: practice questions

Up to 10 questions, from very easy ("just define it") to medium ("use it to do this"). Later questions may build on earlier answers.
- Model answers: [`answers/`](answers/), one class per question (`Q1.java`, `Q2.java`, ...). Facts worth memorising are listed under **Remember**.
- My attempts: [`attempts/`](attempts/), with matching names, written before looking at the answers

Like [Chronicle Queue](../../chroniclequeue/questions/README.md), each `main` restarts itself with the JVM flags Chronicle needs (see [`support.JvmFlags`](../../support/JvmFlags.java)).

| # | Topic | Difficulty | Builds on |
|---|---|---|---|
| 1 | What Chronicle Map is, and sizing it | Very easy | [collections](../../../../../../core/src/main/java/features/collections/questions/README.md) |
| 2 | Persisting a map and sharing it between processes | Easy–medium | Q1 |
| 3 | Off-heap storage: keeping data out of the GC's way | Medium | Q1, [JMH Q5](../../jmh/questions/README.md) |
| 4 | Atomic updates from many threads | Medium | Q1, [concurrency](../../../../../../core/src/main/java/features/concurrency/questions/README.md) |

---

## Q1: What Chronicle Map is, and sizing it
What is Chronicle Map, and how is it different from a `ConcurrentHashMap`? Create a map of user ids to names, sized with `entries`, `averageKey` and `averageValue`. Why must you size it up front? What surprising thing happens if you change a value object after `get`?

## Q2: Persisting a map and sharing it between processes
*Builds on Q1.*
Create a map persisted to a file. Open the same file a second time (as another process would), and show that a write through one is visible through the other. Close everything, reopen the file, and check the data is still there.

## Q3: Off-heap storage: keeping data out of the GC's way
*Builds on Q1 and [JMH Q5](../../jmh/questions/README.md).*
Put 1,000,000 entries into a `HashMap<Long, Long>` and into a Chronicle Map. Compare how much Java heap each uses, and how long a full GC takes. Why does this matter for latency? How does `getUsing` help avoid garbage?

## Q4: Atomic updates from many threads
*Builds on Q1 and [concurrency](../../../../../../core/src/main/java/features/concurrency/questions/README.md).*
Four threads each add 100,000 to counters in a Chronicle Map. Show that `get` + `put` loses updates, and that `merge` (or `compute`) doesn't. How does Chronicle Map lock internally?
