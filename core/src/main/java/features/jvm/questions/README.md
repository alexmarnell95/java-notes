# JVM: practice questions

Up to 10 questions, from very easy ("just define it") to medium ("use it to do this"). Later questions may build on earlier answers.
- Model answers: [`answers/`](answers/), one class per question (`Q1.java`, `Q2.java`, ...). Facts worth memorising are listed under **Remember**.
- My attempts: [`attempts/`](attempts/), with matching names, written before looking at the answers

Several answers need to run Java with particular flags (e.g. a tiny heap). They start a *second* JVM with those flags and print its output, using the helper in `Q4`. That way every answer still runs with a plain "Run".

| # | Topic | Difficulty | Builds on |
|---|---|---|---|
| 1 | JDK, JRE, JVM, bytecode and the JIT | Very easy | |
| 2 | Class loading | Easy | Q1 |
| 3 | Memory areas | Easy | Q1 |
| 4 | `StackOverflowError` vs `OutOfMemoryError` | Easy–medium | Q3 |
| 5 | Heap and stack sizing flags | Easy–medium | Q3, Q4 |
| 6 | How garbage collection works | Medium | Q3 |
| 7 | Choosing a garbage collector | Medium | Q6 |
| 8 | GC logging | Medium | Q7 |
| 9 | Memory leaks | Medium | Q6 |
| 10 | Diagnostic tools: `jcmd`, thread dumps, JFR | Medium | Q8, Q9 |

---

## Q1: JDK, JRE, JVM, bytecode and the JIT
What are the JDK, the JRE and the JVM? Describe what happens between writing `Hello.java` and the CPU running it: `javac`, bytecode, class loading, the interpreter and the JIT compiler. Print the running JVM's name, version and vendor.

## Q2: Class loading
*Builds on Q1.*
- Print the class loader of `String`, of `java.sql.Connection`, and of your own class.
- Show *when* a class's `static {}` block runs. Is it when the class is declared, when it's referenced, or when it's first used?

What does "parent delegation" mean?

## Q3: Memory areas
*Builds on Q1.*
Name and describe the heap (young and old generations), the thread stacks, metaspace, the code cache and direct (off-heap) memory. Say which of them are shared between threads. Print the current heap and non-heap usage using `MemoryMXBean`.

## Q4: `StackOverflowError` vs `OutOfMemoryError`
*Builds on Q3.*
- Cause a `StackOverflowError` and report how deep the recursion got.
- In a separate JVM with `-Xmx16m`, cause an `OutOfMemoryError` and print its message.

Which memory area runs out in each case? Should you ever catch these errors?

## Q5: Heap and stack sizing flags
*Builds on Q3 and Q4.*
Start JVMs with different `-Xms`, `-Xmx`, `-XX:MaxRAMPercentage` and `-Xss` values, and print what each one reports for its max heap and recursion depth. Why do containers usually use `MaxRAMPercentage` rather than `-Xmx`? Why set `-Xms` equal to `-Xmx` on servers?

## Q6: How garbage collection works
*Builds on Q3.*
Explain:
- reachability and GC roots
- the "generational hypothesis"
- minor vs major (full) collections
- what stop-the-world means

Show an object becoming unreachable with a `WeakReference`, and print each collector's collection count and time from `GarbageCollectorMXBean`.

## Q7: Choosing a garbage collector
*Builds on Q6.*
Briefly compare Serial, Parallel, G1, ZGC and Shenandoah: what each optimises for, and when you'd choose it. Start JVMs with `-XX:+UseSerialGC`, `-XX:+UseParallelGC`, `-XX:+UseG1GC` and `-XX:+UseZGC`, and print the collector names each one reports.

## Q8: GC logging
*Builds on Q7.*
Run an allocation-heavy program in a JVM with `-Xlog:gc`, and print the GC log lines. What does each part of a log line tell you? Which flags would you use in production?

## Q9: Memory leaks
*Builds on Q6.*
How can Java have memory leaks when it has a garbage collector? Show a leak through a `static` collection that only ever grows, and watch the used heap climb. List four other common causes, and how you'd find the culprit.

## Q10: Diagnostic tools: `jcmd`, thread dumps, JFR
*Builds on Q8 and Q9.*
From inside a running program, use `jcmd` on your own process to print the VM version, the flags, a thread dump summary and heap info. Then record a short Java Flight Recorder (JFR) file, and print some events from it. When would you reach for each tool?
