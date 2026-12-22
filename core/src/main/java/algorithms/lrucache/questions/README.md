# LRU cache: practice questions

Up to 10 questions, from very easy ("just define it") to medium ("use it to do this"). Later questions may build on earlier answers.
- Model answers: [`answers/`](answers/), one class per question (`Q1.java`, `Q2.java`, ...). Facts worth memorising are listed under **Remember**.
- My attempts: [`attempts/`](attempts/), with matching names, written before looking at the answers
- In the test data, a line with no semicolon is something to print (or work out), and the comment after it is the result to expect.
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
What does "least recently used" mean? Walk through (in a comment) a capacity-3 cache, with the access sequence `A B C A D B`. Which entry is evicted each time? Why must `get` and `put` both be O(1)? Name two other eviction policies.

## Q2: The quick way: `LinkedHashMap`
*Builds on Q1.*
Make an LRU cache in a few lines:
```java
static final class LruCache<K, V> extends LinkedHashMap<K, V> {
    private final int capacity;
    LruCache(int capacity)       // super(16, 0.75f, true): true means "access order", not insertion order
    @Override protected boolean removeEldestEntry(Map.Entry<K, V> eldest)    // true when size() > capacity
}
```
Replay Q1's sequence (`A B C A D B`, capacity 3) on a `LruCache<String, Integer>`: a `get` for each access, and a `put` with any value if the key is missing. Print the keys after each step.

Expected (least recent first):
```
A miss -> [A]
B miss -> [A, B]
C miss -> [A, B, C]
A hit  -> [B, C, A]
D miss -> [C, A, D]      (evicted B)
B miss -> [A, D, B]      (evicted C)
```

## Q3: Building it: a hash map plus a doubly linked list
*Builds on Q1, [hash map](../../hashmap/notes/README.md) and [linked list Q6](../../linkedlist/questions/README.md).*
Build it yourself:
```java
static final class LruCache<K, V> {
    static final class Node<K, V> {
        final K key;               // needed when evicting, to remove it from the map too
        V value;
        Node<K, V> prev, next;
    }
    private final Map<K, Node<K, V>> map = new HashMap<>();
    private final Node<K, V> head, tail;    // sentinels; the list runs from most to least recently used
    LruCache(int capacity)
    V get(K key)                  // null if missing; otherwise moves the node to the front
    V put(K key, V value)         // updates and moves to the front if present; otherwise adds at the front and,
                                  // if over capacity, evicts from the back. Returns the EVICTED value, or null.
    int size()
    Node<K, V> leastRecent()      // the node that would be evicted next (null if empty)
    public String toString()      // just the keys, e.g. "[A C B] (most recent first)"
    // private helpers: moveToFront(node), addFront(node), unlink(node)
}
```
Replay Q1's sequence (`A B C A D B`, capacity 3). At the end, it should print `[B D A] (most recent first)`. Why do you need *both* structures?

**Test data:**
```java
LruCache<String, Integer> cache = new LruCache<>(2);
cache.put("A", 1)          // null: nothing evicted
cache.put("B", 2)          // null
cache.get("A")             // 1: now A is the most recent
cache.put("C", 3)          // 2: evicts B, and returns its value
cache.get("B")             // null
cache.put("A", 10)         // null: replaces A's value, evicts nothing
cache                      // [A C] (most recent first)
cache.size()               // 2
cache.leastRecent().key    // C
```

## Q4: Hit and miss stats and an eviction listener
*Builds on Q3.*
Wrap Q3's cache:
```java
static final class InstrumentedCache<K, V> {
    InstrumentedCache(int capacity, BiConsumer<K, V> onEvict)    // onEvict may be null
    V get(K key)                  // counts a hit or a miss
    void put(K key, V value)      // calls onEvict(key, value) for the entry that was evicted, if any
    double hitRate()              // hits / (hits + misses)
    long hits()
    long misses()
}
```
- With capacity 2 and a listener that prints, put `"a"` → `"1"`, `"b"` → `"2"` and `"c"` → `"3"`, and see `a=1` evicted.
- Then simulate 10,000 requests on a cache of 100, with keys from 0 to 999 where small keys are much more popular (e.g. `(int) Math.min(999, Math.abs(random.nextGaussian()) * 60)` with `new Random(42)`). On a miss, `put` the value ("load it from the database"). Print the hits, misses, hit rate and number of evictions. With exactly that key formula and seed, you should get 8,143 hits, 1,857 misses, a hit rate of 81.4% and 1,757 evictions.

## Q5: Making it thread-safe
*Builds on Q3 and [concurrency](../../../features/concurrency/notes/README.md).*
Write a small interface so both versions can be tested the same way, and a test that hammers a cache:
```java
interface Cache {
    Object get(int key);
    void put(int key, Object value);
    int size();
}
static String hammer(Cache cache)
// 8 threads x 100,000 times: get a random key 0..199, and put it if missing;
// counts any exceptions; returns e.g. "size 50 (capacity 50), exceptions 0"
```
Run it on Q3's cache (capacity 50) and show it breaks (exceptions, or a wrong size). Then fix it:
```java
static final class SynchronizedLruCache<K, V> {
    SynchronizedLruCache(int capacity)       // wraps a Q3.LruCache
    synchronized V get(K key)
    synchronized void put(K key, V value)
    synchronized int size()
}
```
Why does even `get` need a lock here? What would you use in production?
