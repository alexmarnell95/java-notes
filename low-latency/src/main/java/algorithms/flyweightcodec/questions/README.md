# Flyweight codec: practice questions

Up to 10 questions, from very easy ("just define it") to medium ("use it to do this"). Later questions may build on earlier answers.
- Model answers: [`answers/`](answers/), one class per question (`Q1.java`, `Q2.java`, ...). Facts worth memorising are listed under **Remember**.
- My attempts: [`attempts/`](attempts/), with matching names, written before looking at the answers

- Reference implementation: [`examples/`](../examples/)

Do [off-heap memory](../../../features/offheap/questions/README.md) Q2 (records at offsets, byte order) first. A *flyweight* here is a small reusable object that reads and writes a message's fields directly in a buffer, so there's no separate message object to create, copy or garbage-collect. [SBE](../../../../../../../libraries/src/main/java/sbe/questions/README.md) generates exactly this kind of code from a schema.

| # | Topic | Difficulty | Builds on |
|---|---|---|---|
| 1 | A flyweight over a buffer | Easy–medium | [off-heap](../../../features/offheap/questions/README.md) Q2 |
| 2 | A message header and several message types | Medium | Q1 |
| 3 | Variable-length fields | Medium | Q2 |
| 4 | Versioning: adding a field without breaking old readers | Medium | Q2 |
| 5 | Putting it together: against objects and text | Medium | Q1, Q3 |

---

## Q1: A flyweight over a buffer
Write an `OrderFlyweight` with `wrap(buffer, offset)` and getters/setters for `orderId`, `price`, `quantity` and `side`, reading and writing at fixed offsets. Use one flyweight to write 3 orders back to back into a buffer, then read them back.

## Q2: A message header and several message types
*Builds on Q1.*
Put an 8-byte header (template id, block length, version) in front of every message. Encode a mix of `NewOrder` and `Cancel` messages into one buffer, then decode them by reading each header and wrapping the right flyweight.

## Q3: Variable-length fields
*Builds on Q2.*
Add a variable-length `clientRef` text field after the fixed fields, as a length followed by ASCII bytes. Write and read it without creating a `String` on the hot path. Why do variable-length fields usually go at the end?

## Q4: Versioning: adding a field without breaking old readers
*Builds on Q2.*
Version 2 of `NewOrder` adds a `long account` at the end of the fixed block. Show that a version 1 reader can still read version 2 messages, and that a version 2 reader handles version 1 messages, using the header's block length and version.

## Q5: Putting it together: against objects and text
*Builds on Q1 and Q3.*
Encode and decode a million orders with your flyweight, and with a CSV text codec that creates a `String` and an object per message. Compare speed, bytes per message and allocation.
