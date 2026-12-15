# Netty: practice questions

Up to 10 questions, from very easy ("just define it") to medium ("use it to do this"). Later questions may build on earlier answers.
- Model answers: [`answers/`](answers/), one class per question (`Q1.java`, `Q2.java`, ...). Facts worth memorising are listed under **Remember**.
- My attempts: [`attempts/`](attempts/), with matching names, written before looking at the answers

These use Netty 4.2, which replaced `NioEventLoopGroup` with `MultiThreadIoEventLoopGroup` + `NioIoHandler` (older examples online use the old name). Do the [networking](../../../../../../core/src/main/java/features/networking/questions/README.md) questions first. Every answer runs its server and client in the same program, on a free port.

| # | Topic | Difficulty | Builds on |
|---|---|---|---|
| 1 | What Netty is: an echo server and client | Easy | [networking](../../../../../../core/src/main/java/features/networking/questions/README.md) |
| 2 | TCP is a stream: framing messages | Easy–medium | Q1 |
| 3 | `ByteBuf`: indexes, pooling and reference counting | Medium | |
| 4 | A custom binary codec, tested with `EmbeddedChannel` | Medium | Q2, Q3 |
| 5 | Never block the event loop | Medium | Q1, [concurrency](../../../../../../core/src/main/java/features/concurrency/questions/README.md) |
| 6 | Putting it together: a small HTTP server | Medium | Q1, Q5 |

---

## Q1: What Netty is: an echo server and client
What is Netty, and why use it instead of plain sockets? What are event loops, channels, pipelines and handlers? Write a server that echoes each line back in upper case, and a client that sends three lines and prints the replies.

## Q2: TCP is a stream: framing messages
*Builds on Q1.*
Send 100 short messages and one 200 KB message to a server that counts what it receives in each `channelRead`. Why don't the counts match the messages? Fix it with a frame decoder. What framing options does Netty provide?

## Q3: `ByteBuf`: indexes, pooling and reference counting
Write and read a `ByteBuf`. How do its reader and writer indexes work, compared with `ByteBuffer`'s `flip()`? What are pooled and direct buffers? What does reference counting mean, and what happens if you forget to `release()`, or release twice?

## Q4: A custom binary codec, tested with `EmbeddedChannel`
*Builds on Q2 and Q3.*
Write an encoder and a decoder for a `Trade(id, symbol, quantity)` record using a length-prefixed binary format. Test both with `EmbeddedChannel`, with no network, including a message that arrives in three pieces.

## Q5: Never block the event loop
*Builds on Q1 and [concurrency](../../../../../../core/src/main/java/features/concurrency/questions/README.md).*
A handler takes 500 ms for "slow" requests. Show that it delays a *different* client's quick request when they share an event loop. Fix it by running the slow work on a separate executor, and replying from there. What else counts as blocking?

## Q6: Putting it together: a small HTTP server
*Builds on Q1 and Q5.*
Build an HTTP server with `HttpServerCodec` and `HttpObjectAggregator`. `GET /hello?name=Alex` returns a small JSON greeting, and anything else returns 404. Call it with `java.net.http.HttpClient`.
