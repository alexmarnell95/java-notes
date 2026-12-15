# SBE (Simple Binary Encoding): practice questions

Up to 10 questions, from very easy ("just define it") to medium ("use it to do this"). Later questions may build on earlier answers.
- Model answers: [`answers/`](answers/), one class per question (`Q1.java`, `Q2.java`, ...). Facts worth memorising are listed under **Remember**.
- My attempts: [`attempts/`](attempts/), with matching names, written before looking at the answers

The schema is [`libraries/src/main/resources/sbe/orders.xml`](../../../resources/sbe/orders.xml). Gradle's `generateSbe` task (in [`libraries/build.gradle.kts`](../../../../../build.gradle.kts)) turns it into Java classes in the package `sbe.generated`, under `libraries/build/generated/sources/sbe`. It runs automatically before compiling. After changing the schema, rebuild (and reload Gradle in IntelliJ) to see the new classes. Do [Agrona Q1–Q2](../../agrona/questions/README.md) first: SBE generates exactly that kind of flyweight.

| # | Topic | Difficulty | Builds on |
|---|---|---|---|
| 1 | What SBE is: encoding and decoding a message | Easy | [Agrona Q2](../../agrona/questions/README.md) |
| 2 | The message header: several message types in one stream | Easy–medium | Q1 |
| 3 | Repeating groups and variable-length data | Medium | Q1 |
| 4 | Schema evolution: adding a field safely | Medium | Q2 |
| 5 | Putting it together: SBE vs JSON | Medium | Q1, [Jackson](../../jackson/questions/README.md), [JMH Q5](../../jmh/questions/README.md) |

---

## Q1: What SBE is: encoding and decoding a message
What is SBE, and where is it used? What's in the schema, and what does the generator produce? Encode a `NewOrder` into a buffer and decode it again. How many bytes does it take, compared with the same order as JSON?

## Q2: The message header: several message types in one stream
*Builds on Q1.*
Write a `NewOrder`, a `CancelOrder` and another `NewOrder` one after another into a buffer. Read them back without knowing the order in advance, using the message header to choose the right decoder. What does each header field mean?

## Q3: Repeating groups and variable-length data
*Builds on Q1.*
Encode a `BookSnapshot` with two bid levels, three ask levels and a text note. Decode it. Why must fields, groups and variable-length data be written and read in schema order?

## Q4: Schema evolution: adding a field safely
*Builds on Q2.*
Version 1 of the schema added an `account` field to `NewOrder`. Decode a version-0 message (one without `account`) with the version-1 decoder. What does `account()` return? How do old decoders cope with new messages? Which schema changes are safe?

## Q5: Putting it together: SBE vs JSON
*Builds on Q1, [Jackson](../../jackson/questions/README.md) and [JMH Q5](../../jmh/questions/README.md).*
Encode and decode 1,000,000 orders with SBE and with Jackson (JSON). Compare the time per message and the bytes allocated per message. When is JSON still the better choice?
