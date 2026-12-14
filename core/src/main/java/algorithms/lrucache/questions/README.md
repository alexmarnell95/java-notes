# LRU cache: practice questions

Up to 10 questions, from very easy ("just define it") to medium ("use it to do this"). Later questions may build on earlier answers.
- Model answers: [`answers/`](answers/), one class per question (`Q1.java`, `Q2.java`, ...). Facts worth memorising are listed under **Remember**.
- My attempts: [`attempts/`](attempts/), with matching names, written before looking at the answers
- Reference implementation: [`examples/`](../examples/)

| # | Topic | Difficulty | Builds on |
|---|---|---|---|
| 1 | What an LRU cache is | Very easy | |
| 2 | The quick way: `LinkedHashMap` | Easy | Q1 |
| 3 | Building it: a hash map plus a doubly linked list | Medium | Q1, [hash map](../../hashmap/notes/README.md), [linked list Q6](../../linkedlist/questions/README.md) |
| 4 | Hit and miss stats and an eviction listener | Medium | Q3 |
| 5 | Making it thread-safe | Medium | Q3, [concurrency](../../../features/concurrency/notes/README.md) |

---

## Q1: What an LRU cache is
What does "least recently used" mean? Walk through a capacity-3 cache, with the access sequence `A B C A D B`. Which entry is evicted each time? Why must `get` and `put` both be O(1)? Name two other eviction policies.

## Q2: The quick way: `LinkedHashMap`
*Builds on Q1.*
Make an LRU cache in a few lines by extending `LinkedHashMap`, using `accessOrder = true` and `removeEldestEntry`. Replay Q1's sequence.

## Q3: Building it: a hash map plus a doubly linked list
*Builds on Q1, [hash map](../../hashmap/notes/README.md) and [linked list Q6](../../linkedlist/questions/README.md).*
Build `LruCache<K, V>` yourself:
- a `HashMap<K, Node>` for O(1) lookup
- a doubly linked list with sentinels, ordered from most to least recently used

`get` moves the node to the front. `put` inserts at the front, and evicts from the back when full. Why do you need *both* structures?

## Q4: Hit and miss stats and an eviction listener
*Builds on Q3.*
Add hit and miss counters, with a `hitRate()`, and an optional `BiConsumer<K, V>` that's called when an entry is evicted. Use it to simulate caching 10,000 requests for "popular" keys and report the hit rate.

## Q5: Making it thread-safe
*Builds on Q3 and [concurrency](../../../features/concurrency/notes/README.md).*
Show that Q3's cache breaks when 8 threads use it at once. Then fix it. Why does even `get` need a lock here? What would you use in production?
