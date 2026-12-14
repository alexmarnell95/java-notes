# Networking: practice questions

Up to 10 questions, from very easy ("just define it") to medium ("use it to do this"). Later questions may build on earlier answers.
- Model answers: [`answers/`](answers/), one class per question (`Q1.java`, `Q2.java`, ...). Facts worth memorising are listed under **Remember**.
- My attempts: [`attempts/`](attempts/), with matching names, written before looking at the answers

Run the server and the client in the same program, on separate threads, so each answer is self-contained. Bind servers to the loopback address on port `0`, so the OS picks a free port. This avoids clashes and firewall prompts.

| # | Topic | Difficulty | Builds on |
|---|---|---|---|
| 1 | TCP, UDP and multicast | Very easy | |
| 2 | A TCP echo server and client | Easy | Q1 |
| 3 | Serving many clients | Easy–medium | Q2 |
| 4 | Message framing over TCP | Medium | Q2 |
| 5 | UDP datagrams | Easy–medium | Q1 |
| 6 | UDP with timeouts and retries | Medium | Q5 |
| 7 | Multicast | Medium | Q5 |
| 8 | Socket options and timeouts | Medium | Q2 |
| 9 | HTTP with `HttpClient` | Easy–medium | |
| 10 | Putting it together: a key-value server | Medium | Q3, Q4 |

---

## Q1: TCP, UDP and multicast
Compare TCP, UDP and multicast:
- Is each connection-based?
- Does it guarantee delivery and ordering?
- Does it keep message boundaries?
- What's its typical use?

What are an IP address, a port and a socket? Why might a trading system use UDP multicast for market data, but TCP for orders?

## Q2: A TCP echo server and client
*Builds on Q1.*
Write a `ServerSocket` that accepts **one** client, reads lines, and sends each one back in upper case. Write a client that connects, sends three lines and prints the replies. Close everything properly.

## Q3: Serving many clients
*Builds on Q2.*
Change the server so it handles **many** clients at the same time, with one virtual thread per connection. Connect 5 clients at once and show that they're all served. What would happen with Q2's single-threaded server?

## Q4: Message framing over TCP
*Builds on Q2.*
TCP is a byte *stream*. Send three binary messages of different lengths using a **length prefix** (`writeInt(length)`, then the bytes), and read them back exactly. Why can't you assume that one `write` on the sender equals one `read` on the receiver? Name two other framing methods.

## Q5: UDP datagrams
*Builds on Q1.*
Send three datagrams from one `DatagramSocket` to another, and print them on the receiving side with the sender's address. What happens if the receive buffer is smaller than the packet? What's the practical maximum size for a datagram?

## Q6: UDP with timeouts and retries
*Builds on Q5.*
Write a UDP "ping" client that sends a request and waits up to 200 ms for a reply, retrying up to 3 times. The server deliberately ignores the first two requests. Why does reliability have to be built into the application when using UDP?

## Q7: Multicast
*Builds on Q5.*
Start two receivers that join the multicast group `239.1.2.3` and a sender that sends three "price updates" to the group. Both receivers should get every message. What's special about addresses in the `224.0.0.0/4` range? What does TTL control?

## Q8: Socket options and timeouts
*Builds on Q2.*
Show:
- a connect timeout to an address that never answers
- a read timeout (`setSoTimeout`) on a server that never replies

Turn on `TCP_NODELAY` and explain what Nagle's algorithm is, and why low-latency systems disable it. Also mention `SO_REUSEADDR` and `SO_KEEPALIVE`.

## Q9: HTTP with `HttpClient`
Start a tiny HTTP server with the JDK's `com.sun.net.httpserver.HttpServer`, with:
- `GET /hello`, which returns text
- `POST /echo`, which returns the request body

Call both with `java.net.http.HttpClient`, once synchronously and once with `sendAsync`. Print the status codes and bodies.

## Q10: Putting it together: a key-value server
*Builds on Q3 and Q4.*
Build a TCP server with a line-based protocol: `SET key value`, `GET key`, `DEL key` and `QUIT`. Replies are `OK`, the value, `NOT_FOUND` or `ERROR <reason>`. Serve each client on a virtual thread, and store the data in a `ConcurrentHashMap`. Test it with two clients at once.
