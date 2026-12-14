# java-notes
This repo is a personal reference for learning core and low-latency Java. It holds worked examples, practice questions and short notes.

## Layout
```
core/            Core Java (collections, concurrency, generics, ...)
low-latency/     Low-latency Java (memory model, lock-free, GC, mechanical sympathy, ...)
libraries/       Third-party libraries (Log4j, Agrona, Chronicle, ...); examples/<library>/, notes/<library>.md
  notes/         Short markdown notes, one per topic; README.md is the index
  questions/     Practice questions, NNN-title.md; README.md is the index
  src/main/java/javanotes/<module>/
    examples/<topic>/   Runnable example classes demonstrating a tool or technique
    questions/qNNN/     Worked solutions to the questions
  src/test/java/...     Tests that check the worked solutions
templates/       Starting points for a new note or question
buildSrc/        Shared Gradle build setup (Java 27 toolchain, JUnit 6)
```

## Build and run
```bash
./gradlew build                  # compile and test everything
./gradlew :core:test             # test one module
./gradlew :core:test --tests '*SomeTest*'   # run matching tests
```
Run an example from its `main` method in IntelliJ.

## Adding things
- **Note:** copy `templates/note.md` to `<module>/notes/<topic>.md` and add a row to `<module>/notes/README.md`.
- **Question:** copy `templates/question.md` to `<module>/questions/NNN-title.md`. Put the solution in `questions/qNNN/`, add a test, and add a row to the questions index.
- **Example:** add a class under `examples/<topic>/` and link it from the topic's note.
