# java-notes
This repo is a personal reference for learning core and low-latency Java. It holds worked examples, practice questions and short notes.

## Layout
`core` and `low-latency` split topics into **features** (what Java itself provides) and **algorithms** (things I implement myself). `libraries` has one topic per library instead. Every topic has the same three parts:
```
core/            Core Java (collections, concurrency, generics, ...)
low-latency/     Low-latency Java (memory model, lock-free, GC, mechanical sympathy, ...)
libraries/       Third-party libraries (Spring, Log4j, Agrona, Chronicle, ...): one topic per library

<module>/src/main/java/features/<topic>/      e.g. threading, collections
<module>/src/main/java/algorithms/<topic>/    e.g. ringbuffer, lrucache
libraries/src/main/java/<library>/            e.g. agrona
  examples/      A small runnable class showing how to use the feature
  questions/
    README.md    Up to 10 questions, from very easy to medium
    answers/     Model answers: Q1.java, Q2.java, ...
    attempts/    My own attempts, with names matching the answers
  notes/
    README.md    Short notes on the topic

templates/       Starting points for a topic's notes and questions READMEs
buildSrc/        Shared Gradle build setup (Java 27 toolchain, JUnit 6; libraries and low-latency override it to Java 21)
```
Example: [`core/src/main/java/features/threading/`](core/src/main/java/features/threading/)

**Where to start:** each module has a README with a suggested route through it, and each area inside has a detailed priority table:

| Order | Module | Route | Detailed tables |
|---|---|---|---|
| 1 | Core | [core/README.md](core/README.md) | [features](core/src/main/java/features/README.md), [algorithms](core/src/main/java/algorithms/README.md) |
| 2 | Libraries (everyday stages 1–2 can start early, alongside core) | [libraries/README.md](libraries/README.md) | [libraries](libraries/src/main/java/README.md) |
| 3 | Low latency | [low-latency/README.md](low-latency/README.md) | [features](low-latency/src/main/java/features/README.md), [algorithms](low-latency/src/main/java/algorithms/README.md) |

## Adding a topic
1. Create `<module>/src/main/java/features/<topic>/` (or `algorithms/<topic>/`) with `examples/`, `questions/answers/`, `questions/attempts/` and `notes/`. Topic names must be valid package names: lowercase, no hyphens.
2. Copy `templates/notes-README.md` to `notes/README.md` and `templates/questions-README.md` to `questions/README.md`.
3. Java packages follow the folders, e.g. `package features.threading.questions.answers;`.

## Build and run
```bash
./gradlew build          # compile everything
./gradlew :core:build    # one module
```
Run an example or answer from its `main` method in IntelliJ.
