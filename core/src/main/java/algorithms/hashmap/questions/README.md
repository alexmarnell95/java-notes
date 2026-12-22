# Hash map: practice questions

Up to 10 questions, from very easy ("just define it") to medium ("use it to do this"). Later questions may build on earlier answers.
- Model answers: [`answers/`](answers/), one class per question (`Q1.java`, `Q2.java`, ...). Facts worth memorising are listed under **Remember**.
- My attempts: [`attempts/`](attempts/), with matching names, written before looking at the answers
- In the test data, a line with no semicolon is something to print (or work out), and the comment after it is the result to expect.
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

In `main`, print `hashCode()` and a bucket index out of 16 for the keys `"apple"`, `"banana"`, `"cherry"`, `"Aa"` and `"BB"`. (Use `Math.floorMod(hash, 16)`, because a hash code can be negative.) The last two have the same hash code, so they always collide.

Expected buckets: 10, 5, 9, 0 and 0.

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
Compare keys with `equals`, not `==`. Allow for two keys in the same bucket: `"Aa"` and `"BB"` have the same hash code.

**Test data:**
```java
MyHashMap<String, Integer> ages = new MyHashMap<>();
ages.put("Alice", 30)    // null
ages.put("Bob", 25)      // null
ages.put("Alice", 31)    // 30: the old value
ages.get("Alice")        // 31
ages.get("Carol")        // null
ages.put("Aa", 1);
ages.put("BB", 2);
ages.get("Aa")           // 1
ages.get("BB")           // 2
```

## Q3: `remove`, `size` and `null` keys
*Builds on Q2.*
Copy Q2's map and add:
```java
V remove(K key)                // returns the removed value, or null
boolean containsKey(K key)
int size()
```
Allow one `null` key, as `HashMap` does (put it in bucket 0, and use `Objects.equals` / `Objects.hashCode`). A shared `private Entry<K, V> find(Object key)` helper keeps `get` and `containsKey` short. Show that `put(null, ...)` works, and that a key mapped to `null` is still "contained". Why can't `get` returning `null` tell you whether the key exists?

**Test data:**
```java
MyHashMap<String, String> map = new MyHashMap<>();
map.put("a", "apple");
map.put(null, "null key works");
map.put("nothing", null);
map.size()                    // 3
map.get(null)                 // null key works
map.get("nothing")            // null
map.containsKey("nothing")    // true
map.get("missing")            // null
map.containsKey("missing")    // false
map.remove("a")               // apple
map.remove("a")               // null: already gone
map.size()                    // 2
```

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
Put the keys 1 to 100 with the values `"value-1"` to `"value-100"`, printing `capacity()` each time it changes, then check that every value can still be found. Why does each entry have to be rehashed? What's the Big-O of `put` now? Why is creating a `HashMap` with a sensible initial capacity a good idea?

Expected: the capacity goes from 16 to 32 on the 13th entry, 64 on the 25th, 128 on the 49th and 256 on the 97th, so `resizes` is 4. `get(77)` gives `value-77`.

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
Put 20,000 of each (ids 0 to 19,999) into a `java.util.HashMap` and time getting them all back. Why does `HashMap` use a power-of-two size with `hash & (n - 1)`, and why does it first do `h ^ (h >>> 16)`? What does Java 8+ do with very long buckets (and why does it help less for `BadKey`, which isn't `Comparable`)?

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

**Test data:**
```java
IntIntMap map = new IntIntMap(16);
for (int k = 1; k <= 10; k++) {
    map.put(k * 16, k);
}
map.get(48, -1)       // 3
map.remove(16)        // true
map.remove(16)        // false: already gone
map.get(16, -1)       // -1
map.get(160, -1)      // 10: check all the others too
map.put(48, 99);
map.get(48, -1)       // 99
```

## Q7: Putting it together: word frequencies
*Builds on Q4.*
Use your Q4 `MyHashMap<String, Integer>` to count how often each word appears in this paragraph (split it on spaces and line breaks, lower-case each word, and strip anything that isn't a letter):
```java
String text = """
        The quick brown fox jumps over the lazy dog. The dog sleeps;
        the fox runs. A quick fox is a happy fox!""";
``` Count the same words with `java.util.HashMap.merge`, and check that both give the same count for every word.

Expected: `fox` 4, `the` 4, `dog` 2, and 13 distinct words.
