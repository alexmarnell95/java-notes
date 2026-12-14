# Hash map: practice questions

Up to 10 questions, from very easy ("just define it") to medium ("use it to do this"). Later questions may build on earlier answers.
- Model answers: [`answers/`](answers/), one class per question (`Q1.java`, `Q2.java`, ...). Facts worth memorising are listed under **Remember**.
- My attempts: [`attempts/`](attempts/), with matching names, written before looking at the answers
- Reference implementation: [`examples/`](../examples/)

| # | Topic | Difficulty | Builds on |
|---|---|---|---|
| 1 | How a hash map works | Very easy | [equals and hashCode](../../../features/equalshashcode/notes/README.md) |
| 2 | Separate chaining: `put` and `get` | Easy–medium | Q1, [linked list](../../linkedlist/notes/README.md) |
| 3 | `remove`, `size` and `null` keys | Medium | Q2 |
| 4 | Load factor and resizing | Medium | Q3 |
| 5 | Bad hash codes, hash spreading and power-of-two sizes | Medium | Q4 |
| 6 | Open addressing: a primitive `int` → `int` map | Medium | Q1 |
| 7 | Putting it together: word frequencies | Easy–medium | Q4 |

---

## Q1: How a hash map works
Explain the steps from a key to a bucket. What's a collision? What are the average and worst-case Big-O of `get` and `put`? Why must equal keys have equal hash codes?

## Q2: Separate chaining: `put` and `get`
*Builds on Q1 and [linked list](../../linkedlist/notes/README.md).*
Implement `MyHashMap<K, V>` with an array of 16 buckets. Each bucket holds a linked list of `Entry` nodes. Implement `put` (which replaces the value if the key exists and returns the old value) and `get`.

## Q3: `remove`, `size` and `null` keys
*Builds on Q2.*
Add `remove(key)`, `size()` and `containsKey(key)`. Allow one `null` key, as `HashMap` does. Why can't `get` returning `null` tell you whether the key exists?

## Q4: Load factor and resizing
*Builds on Q3.*
When `size > capacity * 0.75`, double the bucket array and move every entry to its new bucket. Why does each entry have to be rehashed? What's the Big-O of `put` now? Why is creating a `HashMap` with a sensible initial capacity a good idea?

## Q5: Bad hash codes, hash spreading and power-of-two sizes
*Builds on Q4.*
Time 20,000 `get`s on a map whose keys all return the same `hashCode`, and compare with good keys. Why does `HashMap` use a power-of-two size with `hash & (n - 1)`, and why does it first do `h ^ (h >>> 16)`? What does Java 8+ do with very long buckets?

## Q6: Open addressing: a primitive `int` → `int` map
*Builds on Q1.*
Build a map from `int` to `int` with no `Entry` objects or boxing: parallel `int[] keys` and `int[] values`, and linear probing. What makes `remove` tricky with open addressing? Why do low-latency libraries (Agrona, Eclipse Collections, fastutil) offer maps like this?

## Q7: Putting it together: word frequencies
*Builds on Q4.*
Use your `MyHashMap` to count how often each word appears in a paragraph, and check the result against `java.util.HashMap.merge`.
