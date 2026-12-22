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

Run the server and the client(s) in the same program: start the server on a background thread, then connect to it from `main`. Bind servers to `InetAddress.getLoopbackAddress()` on port `0`, which asks the OS for any free port, and read the real port back with `getLocalPort()`. That way the answers never clash with something already running.

## Q1: TCP, UDP and multicast
Compare TCP, UDP and multicast, as a comment or a small table:
- Is each connection-based?
- Does it guarantee delivery and ordering?
- Does it keep message boundaries?
- What's its typical use?

What are an IP address, a port and a socket? Why might a trading system use UDP multicast for market data, but TCP for orders?

## Q2: A TCP echo server and client
*Builds on Q1.*
- **Server:** a `ServerSocket` that accepts **one** client on a background thread, reads lines with a `BufferedReader`, and sends each one back in upper case with a `PrintWriter` (auto-flush on). It stops when the client disconnects (`readLine()` returns `null`).
- **Client:** connects with a `Socket`, sends `"hello"`, `"tcp"` and `"world"`, and prints each reply, e.g. `sent hello, got HELLO`.

Use UTF-8 for both directions, and close everything with `try`-with-resources.

## Q3: Serving many clients
*Builds on Q2.*
Change the server so it handles **many** clients at the same time:
- an accept loop on its own thread that hands each new connection to `Executors.newVirtualThreadPerTaskExecutor()`
- a handler for one connection:
  ```java
  static void handle(Socket client)    // reads the client's name, sleeps 100 ms (slow work), replies "hello <name>"
  ```

Connect 5 clients at once, named `client-1` to `client-5` (each on its own virtual thread), and time how long it takes for all of them to be answered. It should be about 100 ms, not 500. What would happen with Q2's single-threaded server?

## Q4: Message framing over TCP
*Builds on Q2.*
TCP is a byte *stream*. Write a **length-prefixed** framing:
```java
static void writeMessage(DataOutputStream out, String text) throws IOException    // writeInt(byte length), then the UTF-8 bytes
static String readMessage(DataInputStream in) throws IOException                  // readInt, then readFully exactly that many bytes
```
Send three messages of very different lengths: `"short"`, `"x".repeat(100_000)` and `""`. Read them back exactly, printing each length.

Why can't you assume that one `write` on the sender equals one `read` on the receiver? Name two other framing methods.

## Q5: UDP datagrams
*Builds on Q1.*
Create two `DatagramSocket`s on the loopback address. Send three short datagrams (`"one"`, `"two"` and `"three"`) from one to the other, and on the receiving side print each message with the sender's port.

Then send `"0123456789"`, and receive it into a `DatagramPacket` with only a 4-byte buffer. What happens to the rest? What's the practical maximum size for a datagram?

## Q6: UDP with timeouts and retries
*Builds on Q5.*
Write a UDP "ping" client:
- it sends `"ping"`, then waits up to 200 ms for a reply (`setSoTimeout(200)`)
- on `SocketTimeoutException` it retries, up to 3 attempts in total, printing each attempt

The server (on a background thread) deliberately ignores the first two requests, then replies `"pong"`. Why does reliability have to be built into the application when using UDP?

Expected: attempts 1 and 2 time out, and attempt 3 gets `pong`.

## Q7: Multicast
*Builds on Q5.*
Start two receivers (threads with their own `MulticastSocket`) that join the group `static final String GROUP = "239.1.2.3";` on a chosen network interface, then a sender that sends three "price updates" (`"AAPL 190.10"`, `"AAPL 190.12"` and `"AAPL 190.09"`) to the group, with a TTL of 0 so nothing leaves your machine. Both receivers should print every message.

Pick the interface with a helper:
```java
static NetworkInterface pickInterface() throws IOException    // the loopback interface if it supports multicast, otherwise the first one that's up and does
```
Give the receivers a timeout, and print a helpful message if nothing arrives (some networks block multicast). What's special about addresses in the `224.0.0.0/4` range? What does TTL control?

## Q8: Socket options and timeouts
*Builds on Q2.*
Show:
- a connect timeout: `socket.connect(new InetSocketAddress("10.255.255.1", 81), 300)` to an address that never answers (catch the exception, and print how long it took)
- a read timeout: connect to a server that accepts but never replies, `setSoTimeout(200)`, and catch the `SocketTimeoutException` from `read`

Turn on `TCP_NODELAY` (`setTcpNoDelay(true)`) and `SO_KEEPALIVE`, and print them. Explain what Nagle's algorithm is, and why low-latency systems disable it. Also explain `SO_REUSEADDR` and `SO_KEEPALIVE`.

## Q9: HTTP with `HttpClient`
Start a tiny HTTP server with the JDK's `com.sun.net.httpserver.HttpServer` on a free loopback port, with:
- `GET /hello`, which returns `"hello from the server"`
- `POST /echo`, which returns `"you sent: "` plus the request body, or `405` with the body `"POST only"` for any other method

Write a helper for the handlers:
```java
static void respond(HttpExchange exchange, int status, String body) throws IOException    // sends the status and a UTF-8 body
```
Call the server with `java.net.http.HttpClient`: `GET /hello` with `send` (synchronous), `POST /echo` with `sendAsync` and the body `"some data"`, and `GET /echo` to see the 405. Print each status code and body, then stop the server.

Expected: `200 hello from the server`, `200 you sent: some data` and `405 POST only`.

## Q10: Putting it together: a key-value server
*Builds on Q3 and Q4.*
Build a TCP server with a line-based protocol, storing the data in a `static final ConcurrentHashMap<String, String> STORE`:
```java
static String execute(String line)
// "SET key value" -> "OK"; "GET key" -> the value or "NOT_FOUND"; "DEL key" -> "OK" or "NOT_FOUND";
// anything else -> "ERROR <reason>", e.g. "ERROR unknown command FLY" or "ERROR usage: GET key"
static void serve(Socket client)    // reads lines and replies with execute(line), until "QUIT" or disconnect
static void runClient(String name, int port, List<String> commands) throws IOException
// connects, sends each command, prints "<name>: <command> -> <reply>", then sends QUIT
```
Accept clients in a loop and serve each on a virtual thread. Test it with `alice` first, then `bob` and `carol` at the same time:

| Client | Command | Reply |
|---|---|---|
| alice | `SET colour blue` | `OK` |
| alice | `GET colour` | `blue` |
| bob | `GET colour` | `blue` |
| bob | `SET size large` | `OK` |
| bob | `DEL colour` | `OK` |
| bob | `GET colour` | `NOT_FOUND` |
| carol | `FLY away` | `ERROR unknown command FLY` |
| carol | `GET` | `ERROR usage: GET key` |
| carol | `SET only-key` | `ERROR usage: SET key value` |
