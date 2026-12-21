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
Explain (in comments) the steps from a key to a bucket. What's a collision? What are the average and worst-case Big-O of `get` and `put`? Why must equal keys have equal hash codes?

In `main`, print `hashCode()` and a bucket index out of 16 for a few `String` keys, including `"Aa"` and `"BB"`: they have the same hash code, so they always collide.

## Q2: Separate chaining: `put` and `get`
*Builds on Q1 and [linked list](../../linkedlist/notes/README.md).*
Write:
```java
static final class MyHashMap<K, V> {
    private static final class Entry<K, V> {
        final K key;
        V value;
        Entry<K, V> next;          // the next entry in the same bucket
    }
    @SuppressWarnings("unchecked")
    private final Entry<K, V>[] buckets = (Entry<K, V>[]) new Entry<?, ?>[16];
    private int indexFor(int hash)     // a bucket index in 0..15, even for negative hashes
    V put(K key, V value)              // replaces the value if the key exists, returning the old value; otherwise null
    V get(K key)                       // null if the key isn't there
}
```
Compare keys with `equals`, not `==`. Put a few entries, replace one, and get a missing key.

## Q3: `remove`, `size` and `null` keys
*Builds on Q2.*
Copy Q2's map and add:
```java
V remove(K key)                // returns the removed value, or null
boolean containsKey(K key)
int size()
```
Allow one `null` key, as `HashMap` does (put it in bucket 0, and use `Objects.equals` / `Objects.hashCode`). A shared `private Entry<K, V> find(Object key)` helper keeps `get` and `containsKey` short. Show that `put(null, ...)` works, and that a key mapped to `null` is still "contained". Why can't `get` returning `null` tell you whether the key exists?

## Q4: Load factor and resizing
*Builds on Q3.*
Copy your map and make it grow:
```java
private static final double LOAD_FACTOR = 0.75;
private Entry<K, V>[] buckets = newTable(16);
private static <K, V> Entry<K, V>[] newTable(int capacity)
private static int indexFor(Object key, int capacity)
V put(K key, V value)          // after adding a new key: if size > capacity * LOAD_FACTOR, resize()
private void resize()          // doubles the bucket array and moves every entry to its new bucket
V get(K key)
int capacity()                 // the current number of buckets
int resizes;                   // counts resize() calls, for the demo
```
Put 100 entries, printing `capacity()` each time it changes, then check that every value can still be found. Why does each entry have to be rehashed? What's the Big-O of `put` now? Why is creating a `HashMap` with a sensible initial capacity a good idea?

## Q5: Bad hash codes, hash spreading and power-of-two sizes
*Builds on Q4.*
Compare two key types:
```java
record GoodKey(int id) { }                  // the record's own hashCode
record BadKey(int id) {
    @Override public int hashCode()          // always 42: legal, but every key collides
}
static long timeGets(Map<Object, Integer> map, Object[] keys)    // gets every key; returns the ms taken
```
Put 20,000 of each into a `java.util.HashMap` and time getting them all back. Why does `HashMap` use a power-of-two size with `hash & (n - 1)`, and why does it first do `h ^ (h >>> 16)`? What does Java 8+ do with very long buckets (and why does it help less for `BadKey`, which isn't `Comparable`)?

## Q6: Open addressing: a primitive `int` → `int` map
*Builds on Q1.*
Build a map from `int` to `int` with no `Entry` objects or boxing:
```java
static final class IntIntMap {
    private static final int EMPTY = Integer.MIN_VALUE;     // marks a free slot, so it can't be used as a key
    private final int[] keys;                                // filled with EMPTY at the start
    private final int[] values;
    private final int mask;                                  // capacity - 1
    private int size;
    IntIntMap(int capacityPowerOfTwo)
    private int home(int key)                                // the starting slot: spread the hash bits, then & mask
    void put(int key, int value)                             // linear probing; IllegalStateException if the table is full
    int get(int key, int missingValue)                       // missingValue if the key isn't there
    boolean remove(int key)                                  // false if it wasn't there
}
```
Test it with keys that collide (multiples of 16, in a 16-slot table), then remove one and check the others can still be found. What makes `remove` tricky with open addressing? Why do low-latency libraries (Agrona, Eclipse Collections, fastutil) offer maps like this?

## Q7: Putting it together: word frequencies
*Builds on Q4.*
Use your Q4 `MyHashMap<String, Integer>` to count how often each word appears in a paragraph (lower-case it, and strip anything that isn't a letter). Count the same words with `java.util.HashMap.merge`, and check that both give the same count for every word.
