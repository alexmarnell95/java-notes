# Garbage-free code: practice questions

Up to 10 questions, from very easy ("just define it") to medium ("use it to do this"). Later questions may build on earlier answers.
- Model answers: [`answers/`](answers/), one class per question (`Q1.java`, `Q2.java`, ...). Facts worth memorising are listed under **Remember**.
- My attempts: [`attempts/`](attempts/), with matching names, written before looking at the answers

Do [JIT](../../jit/questions/README.md) Q4 (escape analysis) first. Allocation is measured with `support.Jvm.allocatedBytes()`, which reads the JVM's per-thread allocation counter. Each answer warms the code up first, so the numbers are for the steady state.

| # | Topic | Difficulty | Builds on |
|---|---|---|---|
| 1 | Why garbage-free, and where hidden allocations come from | Easy | |
| 2 | Reusing objects instead of allocating | Easy | Q1 |
| 3 | Primitive collections instead of boxed ones | Easy–medium | Q1 |
| 4 | Text without `String`s: numbers to ASCII bytes | Medium | Q2 |
| 5 | Proving it: counting GCs | Medium | Q1 |
| 6 | Putting it together: a garbage-free message handler | Medium | Q2, Q3, Q4 |

---

## Q1: Why garbage-free, and where hidden allocations come from
Why do low-latency systems avoid allocating on the hot path? Measure the bytes allocated by: string concatenation, autoboxing, a for-each over an `ArrayList`, a capturing lambda, varargs, and `String.format`. Which ones surprise you?

## Q2: Reusing objects instead of allocating
*Builds on Q1.*
A handler creates a new `Order` object and a `StringBuilder` for every message. Rewrite it to reuse one mutable `Order` and one `StringBuilder`. What are the risks of reusing objects?

## Q3: Primitive collections instead of boxed ones
*Builds on Q1.*
Write a small growable `IntList` backed by an `int[]`. Compare the bytes allocated adding a million values to it and to an `ArrayList<Integer>`, and the memory each holds.

## Q4: Text without `String`s: numbers to ASCII bytes
*Builds on Q2.*
Write a `long` price as ASCII digits straight into a `byte[]`, and parse one back, without creating a `String`. Compare the allocation with `Long.toString` / `Long.parseLong`.

## Q5: Proving it: counting GCs
*Builds on Q1.*
Run an allocating loop and a garbage-free loop for a few seconds each, in child JVMs with a small heap and `-Xlog:gc`. Count the collections. What other ways are there to check that code is garbage-free?

## Q6: Putting it together: a garbage-free message handler
*Builds on Q2, Q3 and Q4.*
Handle a stream of ASCII order messages (`"BUY,17,250,10125"`: side, instrument id, quantity, price) from a `byte[]`: parse them without `String`s, update net positions per instrument, and keep a running notional. Show that it allocates 0 bytes per message once warmed up.
