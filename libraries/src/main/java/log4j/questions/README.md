# Log4j: practice questions

Up to 10 questions, from very easy ("just define it") to medium ("use it to do this"). Later questions may build on earlier answers.
- Model answers: [`answers/`](answers/), one class per question (`Q1.java`, `Q2.java`, ...). Facts worth memorising are listed under **Remember**.
- My attempts: [`attempts/`](attempts/), with matching names, written before looking at the answers

The configuration files are in [`libraries/src/main/resources/log4j/`](../../../resources/log4j/). The module-wide default is [`log4j2.xml`](../../../resources/log4j2.xml).

| # | Topic | Difficulty | Builds on |
|---|---|---|---|
| 1 | Why a logging framework, and log levels | Very easy | |
| 2 | Configuration: appenders, layouts and logger levels | Easy | Q1 |
| 3 | Logging well: parameters, laziness and exceptions | Easy–medium | Q2 |
| 4 | Logging to a rolling file | Medium | Q2 |
| 5 | `ThreadContext` (MDC): tagging every line with a request id | Medium | Q2, [concurrency](../../../../../../core/src/main/java/features/concurrency/questions/README.md) |
| 6 | SLF4J: the logging facade | Easy–medium | Q3 |
| 7 | Async loggers and low-latency logging | Medium | Q4, [Disruptor](../../disruptor/questions/README.md) |

---

## Q1: Why a logging framework, and log levels
Why use a logger instead of `System.out.println`? Name the log levels in order. Log one message at each level, and explain why only some of them appear. What are the Log4j *API* and the Log4j *implementation*?

## Q2: Configuration: appenders, layouts and logger levels
*Builds on Q1.*
Write a `log4j2.xml` with a console appender and a pattern layout. Set the root logger to `INFO`, and turn one logger up to `DEBUG`. How are logger names hierarchical? How does the program pick a configuration file?

## Q3: Logging well: parameters, laziness and exceptions
*Builds on Q2.*
- Show why `log.debug("x=" + expensive())` wastes work when DEBUG is off.
- Fix it with `{}` parameters, lambda suppliers and `isDebugEnabled()`.
- Log an exception with its stack trace.

## Q4: Logging to a rolling file
*Builds on Q2.*
Send everything to a file that rolls over at a size limit and keeps 3 old files, while only warnings reach the console. Log enough to cause a rollover, and list the files.

## Q5: `ThreadContext` (MDC): tagging every line with a request id
*Builds on Q2 and [concurrency](../../../../../../core/src/main/java/features/concurrency/questions/README.md).*
Two requests are handled at the same time on different threads. Make every log line show its request id without passing it to every method. Why must you clear the context, especially with thread pools?

## Q6: SLF4J: the logging facade
*Builds on Q3.*
What's a logging facade, and why do libraries log through SLF4J? Log through SLF4J with Log4j doing the actual output. What does a "binding" (provider) do?

## Q7: Async loggers and low-latency logging
*Builds on Q4 and [Disruptor](../../disruptor/questions/README.md).*
Measure how long the *calling* thread spends logging 200,000 messages through a normal logger and through an `AsyncLogger`. Why is async faster for the caller? What are the trade-offs? What does "garbage-free logging" mean?
