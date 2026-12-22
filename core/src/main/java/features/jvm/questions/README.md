# JVM: practice questions

Up to 10 questions, from very easy ("just define it") to medium ("use it to do this"). Later questions may build on earlier answers.
- Model answers: [`answers/`](answers/), one class per question (`Q1.java`, `Q2.java`, ...). Facts worth memorising are listed under **Remember**.
- My attempts: [`attempts/`](attempts/), with matching names, written before looking at the answers
- In the test data, a line with no semicolon is something to print (or work out), and the comment after it is the result to expect.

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
What are the JDK, the JRE and the JVM? Describe (in a comment) what happens between writing `Hello.java` and the CPU running it: `javac`, bytecode, class loading, the interpreter and the JIT compiler.

In `main`, print the running JVM's name, version and vendor (the `java.vm.name`, `java.version` and `java.vendor` system properties, or `Runtime.version()`).

## Q2: Class loading
*Builds on Q1.*
- Print the class loader of `String`, of `java.sql.Connection`, and of your own class (`getClassLoader()`; `null` means the bootstrap loader).
- Show *when* a class's `static {}` block runs, using a nested class:
  ```java
  static final class Lazy {
      static { /* prints "Lazy's static initialiser ran" */ }
      static void hello()    // prints "Lazy.hello()"
  }
  ```
  In `main`, print a line before each step: declare a `Lazy` variable (set to `null`), reference `Lazy.class`, then call `Lazy.hello()`. Which step triggers the initialiser?

What does "parent delegation" mean?

## Q3: Memory areas
*Builds on Q1.*
Name and describe (in a comment) the heap (young and old generations), the thread stacks, metaspace, the code cache and direct (off-heap) memory. Say which of them are shared between threads.

Print the current heap and non-heap usage (used, committed and max) using `ManagementFactory.getMemoryMXBean()`, with a helper:
```java
static String kb(long bytes)    // e.g. "12,345 KB"
```

**Test data:**
```java
kb(2_048)         // 2 KB
kb(12_641_280)    // 12,345 KB
```

## Q4: `StackOverflowError` vs `OutOfMemoryError`
*Builds on Q3.*
- Cause a `StackOverflowError` with a method that calls itself, counting the depth in a static field:
  ```java
  private static int depth;
  static void recurse()    // depth++, then recurse()
  ```
  Catch the error and print how deep it got.
- Cause an `OutOfMemoryError` in a **separate** JVM started with `-Xmx16m`, so it can't harm the main program. You'll reuse this helper in Q5, Q7 and Q8:
  ```java
  // starts `java <jvmFlags> -cp <this classpath> <mainClass> <args>` with ProcessBuilder,
  // waits for it, and returns its output lines (stdout and stderr merged)
  public static List<String> runJava(List<String> jvmFlags, Class<?> mainClass, String... args)

  public static final class FillHeap {
      public static void main(String[] args)    // keeps adding new long[100_000] to a list; catches the OOM and prints its message
  }
  ```
  Hint: `ProcessHandle.current().info().command()` gives the path of the running `java`, and `System.getProperty("java.class.path")` the classpath.

Which memory area runs out in each case? Should you ever catch these errors?

## Q5: Heap and stack sizing flags
*Builds on Q3 and Q4.*
Write a small program for the child JVMs to run:
```java
public static final class Report {
    public static void main(String[] args)    // prints the max heap (MB), current heap (MB) and the recursion depth before a StackOverflowError
}
```
Run it with Q4's `runJava` using different flags: `-Xmx64m`, `-Xms256m -Xmx256m`, `-XX:MaxRAMPercentage=10`, `-Xmx64m -Xss256k` and `-Xmx64m -Xss4m`, and print each set of flags next to its report.

Why do containers usually use `MaxRAMPercentage` rather than `-Xmx`? Why set `-Xms` equal to `-Xmx` on servers?

## Q6: How garbage collection works
*Builds on Q3.*
Explain (in a comment):
- reachability and GC roots
- the "generational hypothesis"
- minor vs major (full) collections
- what stop-the-world means

Then show an object becoming unreachable: make a `WeakReference` to a `new byte[1024]` held in a variable, and print whether `get()` returns `null` after `System.gc()`. Set the variable to `null`, call `System.gc()` again, and print it once more. Finally, allocate some garbage (200 × `new byte[100_000]`) and print each collector's name, collection count and total time from `ManagementFactory.getGarbageCollectorMXBeans()`.

## Q7: Choosing a garbage collector
*Builds on Q6.*
Briefly compare (in a comment) Serial, Parallel, G1, ZGC and Shenandoah: what each optimises for, and when you'd choose it.

Write a `public static final class Report` whose `main` prints the names of the garbage collectors the JVM is using (from `GarbageCollectorMXBean`). Run it with Q4's `runJava` and `-Xmx64m` plus each of `-XX:+UseSerialGC`, `-XX:+UseParallelGC`, `-XX:+UseG1GC` and `-XX:+UseZGC`, and print what each reports.

## Q8: GC logging
*Builds on Q7.*
Write an allocation-heavy program for a child JVM:
```java
public static final class Allocate {
    public static void main(String[] args)    // allocates 300 x new byte[200_000], keeping every 10th one in a list
}
```
Run it with Q4's `runJava` and `-Xmx32m -XX:+UseG1GC -Xlog:gc`, and print the GC log lines. What does each part of a log line tell you? Which flags would you use in production (as a comment)?

## Q9: Memory leaks
*Builds on Q6.*
How can Java have memory leaks when it has a garbage collector? Show a leak:
```java
static final List<byte[]> REQUEST_HISTORY = new ArrayList<>();
static void handleRequest()           // allocates a 100 KB byte[] and adds it to REQUEST_HISTORY "for debugging"; never cleared
static long usedHeapAfterGcMb()       // runs System.gc(), then returns the used heap in MB
```
Call `handleRequest()` in batches (e.g. 5 batches of 200) and print the used heap after each batch: it should keep climbing.

List (in a comment) four other common causes of leaks, and how you'd find the culprit.

## Q10: Diagnostic tools: `jcmd`, thread dumps, JFR
*Builds on Q8 and Q9.*
Write a helper that runs `jcmd` against your own process:
```java
static List<String> jcmd(String... command)
// runs <java.home>/bin/jcmd (jcmd.exe on Windows) <this process's pid> <command...>, returns the output lines
```
Use it to print the VM version (`VM.version`), the start of the flags (`VM.flags`), the number of threads in a thread dump (`Thread.print`: count the lines starting with `"`) and heap info (`GC.heap_info`).

Then record a short Java Flight Recorder file with `jdk.jfr.Recording`: enable `jdk.GarbageCollection` and `jdk.ThreadSleep`, allocate 50 × `new byte[1_000_000]`, call `System.gc()`, sleep for 20 ms, dump it to a temp file, and print each event's name and duration with `RecordingFile.readAllEvents`. When would you reach for each tool?
