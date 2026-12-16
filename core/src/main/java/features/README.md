# Core Java: features

This folder covers what **Java itself provides**: the language, the standard library and the JVM. The things you build yourself on top of it are in [`../algorithms/`](../algorithms/).

## Setup
Every topic folder has the same layout:
```
<topic>/
  examples/      A small runnable class showing how to use the feature
  questions/
    README.md    Up to 10 questions, from very easy to medium
    answers/     Model answers: Q1.java, Q2.java, ...
    attempts/    My own attempts, with names matching the answers
  notes/
    README.md    Short notes to refer back to
```
Java packages follow the folders, e.g. `package features.threading.examples;`.

### Working through a topic
1. Read up on it and fill in `notes/README.md` as you go.
2. Write or study the class in `examples/` and run it.
3. Try each question in `attempts/` **before** opening `answers/`.
4. Compare your attempt with the model answer, and add anything you missed to the notes.
5. Tick it off below.

## Priority order
Each topic builds on the ones before it. A rough route: the language basics, then working with data, then concurrency, then talking to the outside world, then what happens under the hood.

| # | Topic | Why at this point | Done |
|---|---|---|---|
| 1 | [OOP principles](oop/notes/README.md) | Everything else is written in terms of classes, interfaces and polymorphism. | |
| 2 | [Keywords](keywords/notes/README.md) | When to use `static`, `final`, `transient`, `native` and the rest. Small, and it sharpens how you write every class. | |
| 3 | [equals and hashCode](equalshashcode/notes/README.md) | Small but essential: if you get these wrong, HashMap and HashSet quietly break. Needed for collections. | |
| 4 | [Exceptions](exceptions/notes/README.md) | Every later topic, especially I/O and networking, has to handle failures properly. | |
| 5 | [Generics](generics/notes/README.md) | Makes the collections and streams APIs readable. | |
| 6 | [Collections](collections/notes/README.md) | The data structures you'll use every day. Builds on 3 and 5. | |
| 7 | [Lambdas](lambdas/notes/README.md) | Functional interfaces and method references, which streams and modern APIs rely on. | |
| 8 | [Streams](streams/notes/README.md) | Brings collections and lambdas together. | |
| 9 | [Modern Java](modernjava/notes/README.md) | Records, sealed types and pattern matching tidy up the code for everything that follows. | |
| 10 | [Threading](threading/notes/README.md) | Threads, their lifecycle and the basics of sharing data between them. | |
| 11 | [Concurrency](concurrency/notes/README.md) | `java.util.concurrent`: the tools you should use in place of raw threads. Builds on 10. | |
| 12 | [I/O](io/notes/README.md) | Files, streams, buffers and channels. Needed before networking. | |
| 13 | [Properties and configuration](properties/notes/README.md) | Quick and practical, and the basis of how Spring is configured. | |
| 14 | [Networking](networking/notes/README.md) | TCP, UDP and multicast. Uses I/O (12) and a thread per connection (10-11). | |
| 15 | [JVM](jvm/notes/README.md) | Memory, garbage collection and tuning. Lead-in to the `low-latency` module. | |
| 16 | [Reflection and annotations](reflection/notes/README.md) | How frameworks work under the hood. Lead-in to [Spring](../../../../../libraries/src/main/java/spring/notes/README.md). | |

Topics 1-9 are the everyday core. Once you reach topic 6, you can start on [algorithms](../algorithms/README.md) alongside these.
