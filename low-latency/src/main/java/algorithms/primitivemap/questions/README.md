# Primitive hash map: practice questions

Up to 10 questions, from very easy ("just define it") to medium ("use it to do this"). Later questions may build on earlier answers.
- Model answers: [`answers/`](answers/), one class per question (`Q1.java`, `Q2.java`, ...). Facts worth memorising are listed under **Remember**.
- My attempts: [`attempts/`](attempts/), with matching names, written before looking at the answers

- Reference implementation: [`examples/`](../examples/)

Do core's [hash map](../../../../../../../core/src/main/java/algorithms/hashmap/questions/README.md) first, especially Q6 (an `int` → `int` map with open addressing and backward-shift removal). This topic builds a production-style `long` → `long` map and looks at what makes one fast or slow. [Agrona](../../../../../../../libraries/src/main/java/agrona/questions/README.md) Q3 uses a library one.

| # | Topic | Difficulty | Builds on |
|---|---|---|---|
| 1 | Hash mixing: why `key & mask` isn't enough | Easy–medium | core [hash map](../../../../../../../core/src/main/java/algorithms/hashmap/questions/README.md) Q5 |
| 2 | Removal: tombstones vs backward shift | Medium | Q1, core [hash map](../../../../../../../core/src/main/java/algorithms/hashmap/questions/README.md) Q6 |
| 3 | Resizing: the one slow `put` | Medium | Q1 |
| 4 | Boxing on lookup: what `HashMap<Long, ...>.get` costs | Easy–medium | Q1 |
| 5 | Putting it together: against `HashMap<Long, Long>` | Medium | Q2, Q3, Q4 |

---

## Q1: Hash mixing: why `key & mask` isn't enough
Build a `long` → `long` open-addressing map with linear probing, a power-of-two table and a reserved "missing" value. Insert 100,000 order ids that are all multiples of 1,024, first using `key & mask` as the slot and then with a mixing function. Compare the average probe length.

## Q2: Removal: tombstones vs backward shift
*Builds on Q1 and core's [hash map](../../../../../../../core/src/main/java/algorithms/hashmap/questions/README.md) Q6.*
Implement `remove` with tombstones, then with backward-shift deletion. After a million put/remove cycles, compare how many slots a lookup for a missing key has to probe.

## Q3: Resizing: the one slow `put`
*Builds on Q1.*
Let the map double when it's 60% full. Time every `put` while inserting 5 million keys into a map that starts small. What do the slowest ones look like, and how do you avoid them?

## Q4: Boxing on lookup: what `HashMap<Long, ...>.get` costs
*Builds on Q1.*
Measure the bytes allocated by a million `get(id)` calls on a `HashMap<Long, Long>` with keys above 127, then on your map. Why does it allocate even though the keys already exist? When does escape analysis save you?

## Q5: Putting it together: against `HashMap<Long, Long>`
*Builds on Q2, Q3 and Q4.*
Benchmark random `get`s on 1 million entries in your map and in a `HashMap<Long, Long>`, and compare the memory each uses.
