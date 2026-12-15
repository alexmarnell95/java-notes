# Java Memory Model: practice questions

Up to 10 questions, from very easy ("just define it") to medium ("use it to do this"). Later questions may build on earlier answers.
- Model answers: [`answers/`](answers/), one class per question (`Q1.java`, `Q2.java`, ...). Facts worth memorising are listed under **Remember**.
- My attempts: [`attempts/`](attempts/), with matching names, written before looking at the answers

Do core [threading](../../../../../../../core/src/main/java/features/threading/questions/README.md) and [concurrency](../../../../../../../core/src/main/java/features/concurrency/questions/README.md) first. Some answers show bugs that depend on timing and on the JIT, so a run may occasionally behave differently from the comments. That unpredictability is the point.

| # | Topic | Difficulty | Builds on |
|---|---|---|---|
| 1 | Visibility: the loop that never stops | Very easy | |
| 2 | Happens-before | Easy | Q1 |
| 3 | Reordering: seeing the impossible | Medium | Q2 |
| 4 | Atomicity: `volatile` is not enough for `count++` | Easy | Q1 |
| 5 | Safe publication, `final` fields and escaping `this` | Medium | Q2 |
| 6 | Putting it together: data races vs race conditions | Medium | Q4, Q5 |

---

## Q1: Visibility: the loop that never stops
A worker thread loops `while (running)`, and the main thread sets `running = false` after 100 ms. Why might the worker never stop? Show it, and fix it with `volatile`.

## Q2: Happens-before
*Builds on Q1.*
What is the Java Memory Model, and what does *happens-before* mean? List the main happens-before rules. Use one `volatile` flag to safely hand several plain fields from one thread to another.

## Q3: Reordering: seeing the impossible
*Builds on Q2.*
Thread A runs `x = 1; r1 = y;` and thread B runs `y = 1; r2 = x;`. Can both `r1` and `r2` end up 0? Run it a million times and count. Then make `x` and `y` `volatile` and count again. Explain the results.

## Q4: Atomicity: `volatile` is not enough for `count++`
*Builds on Q1.*
Four threads each increment a `volatile int` 100,000 times. Why is the total wrong? Fix it two ways. Are writes to `long` and `double` fields atomic?

## Q5: Safe publication, `final` fields and escaping `this`
*Builds on Q2.*
What is *safe publication*? What special guarantee do `final` fields have? Show a constructor that leaks `this` before its fields are set. Write a correct double-checked lazy initialisation.

## Q6: Putting it together: data races vs race conditions
*Builds on Q4 and Q5.*
What's the difference between a data race and a race condition? Show a lazy cache where every field is `volatile`, so there are no data races, but it still does the expensive work several times. Fix it with `compareAndSet` (or `computeIfAbsent`).
