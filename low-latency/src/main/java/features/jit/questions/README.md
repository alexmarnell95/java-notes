# JIT compilation: practice questions

Up to 10 questions, from very easy ("just define it") to medium ("use it to do this"). Later questions may build on earlier answers.
- Model answers: [`answers/`](answers/), one class per question (`Q1.java`, `Q2.java`, ...). Facts worth memorising are listed under **Remember**.
- My attempts: [`attempts/`](attempts/), with matching names, written before looking at the answers

Do [latency measurement](../../latencymeasurement/questions/README.md) Q3 (warm-up) first. Several answers run a small program in a child JVM with diagnostic flags (`-XX:+PrintCompilation`, `-XX:+PrintInlining`, ...) and print the interesting lines of its output. The `support.Jvm` helper does that. The exact output depends on the JDK version.

| # | Topic | Difficulty | Builds on |
|---|---|---|---|
| 1 | Watching the JIT: `-XX:+PrintCompilation` | Easy | [latency measurement](../../latencymeasurement/questions/README.md) Q3 |
| 2 | Inlining | Easy–medium | Q1 |
| 3 | Monomorphic, bimorphic and megamorphic calls | Medium | Q2 |
| 4 | Escape analysis: allocations that disappear | Medium | Q2 |
| 5 | Deoptimisation: when compiled code is thrown away | Medium | Q1, Q3 |
| 6 | Putting it together: loops, bounds checks and SIMD | Medium | Q2, Q4 |

---

## Q1: Watching the JIT: `-XX:+PrintCompilation`
Run a program with a hot method using `-XX:+PrintCompilation`, and find that method in the output. What do the columns and tier levels mean? What does `%` mean, and "made not entrant"?

## Q2: Inlining
*Builds on Q1.*
What is inlining, and why is it the most important JIT optimisation? Use `-XX:+PrintInlining` to see a small call chain being inlined, and a large method that isn't. What are the size limits?

## Q3: Monomorphic, bimorphic and megamorphic calls
*Builds on Q2.*
Benchmark calling an interface method at a call site that sees 1, 2, 3 and 4 different implementations. Explain the results. What can you do about it in hot code?

## Q4: Escape analysis: allocations that disappear
*Builds on Q2.*
A loop creates a small `Point` object on every iteration but never lets it escape. Measure the bytes allocated with escape analysis on and off (`-XX:-DoEscapeAnalysis`). What is scalar replacement, and what stops it from working?

## Q5: Deoptimisation: when compiled code is thrown away
*Builds on Q1 and Q3.*
Warm a method up with only one type, then call it with a second type. Show the "made not entrant" event and the effect on timing. What kinds of assumptions does the JIT make that can be broken later?

## Q6: Putting it together: loops, bounds checks and SIMD
*Builds on Q2 and Q4.*
Time a simple loop over `int[]`s (`out[i] = a[i] * 3 + b[i]`) with the JIT's auto-vectorisation on and off (`-XX:-UseSuperWord`). What are bounds-check elimination and loop unrolling? How do you write loops the JIT can optimise well?
