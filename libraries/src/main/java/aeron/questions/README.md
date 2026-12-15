# Aeron: practice questions

Up to 10 questions, from very easy ("just define it") to medium ("use it to do this"). Later questions may build on earlier answers.
- Model answers: [`answers/`](answers/), one class per question (`Q1.java`, `Q2.java`, ...). Facts worth memorising are listed under **Remember**.
- My attempts: [`attempts/`](attempts/), with matching names, written before looking at the answers

Aeron is built on [Agrona](../../agrona/questions/README.md), so each `main` restarts itself with the same JVM flag. Each answer starts its own embedded media driver, so there's nothing to install.

| # | Topic | Difficulty | Builds on |
|---|---|---|---|
| 1 | What Aeron is: publishing and subscribing over IPC | Easy | [Agrona](../../agrona/questions/README.md) |
| 2 | `offer` results, back pressure and `tryClaim` | Medium | Q1 |
| 3 | UDP, and messages bigger than one packet | Medium | Q1, [networking](../../../../../../core/src/main/java/features/networking/questions/README.md) |
| 4 | Putting it together: measuring round-trip latency | Medium | Q2, [HdrHistogram](../../hdrhistogram/questions/README.md) |

---

## Q1: What Aeron is: publishing and subscribing over IPC
What is Aeron, and what's the media driver? What are channels, stream ids, publications and subscriptions? Start an embedded driver, publish five messages over `aeron:ipc`, and poll them from a subscription.

## Q2: `offer` results, back pressure and `tryClaim`
*Builds on Q1.*
What does `offer` return? Show `NOT_CONNECTED` (no subscriber yet), and `BACK_PRESSURED` (a subscriber that doesn't keep up). Write a send loop that handles both properly. Then send with `tryClaim` instead. What's the difference?

## Q3: UDP, and messages bigger than one packet
*Builds on Q1 and [networking](../../../../../../core/src/main/java/features/networking/questions/README.md).*
Publish over UDP on localhost. Send a 10 KB message, larger than one network packet. Show what a plain handler receives, and fix it with a `FragmentAssembler`. How does Aeron make UDP reliable?

## Q4: Putting it together: measuring round-trip latency
*Builds on Q2 and [HdrHistogram](../../hdrhistogram/questions/README.md).*
A "ping" thread sends a timestamp on one stream. A "pong" thread echoes it back on another. Measure 100,000 round trips over IPC and over UDP with a histogram, and compare the percentiles.
