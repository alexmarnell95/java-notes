package algorithms.hashmap.questions.answers;

/**
 * Q2: Separate chaining: put and get.
 *
 * buckets[i] is the head of a linked list of entries whose keys landed in bucket i.
 * put: find the bucket, walk its list. If the key is already there, replace the value (and return the
 *      old one). Otherwise add a new entry at the head of the list.
 * get: find the bucket, walk its list, compare with equals.
 *
 * Remember:
 * - Math.floorMod(hash, n), not hash % n: hashCode can be NEGATIVE, and % would then give a negative index.
 * - Compare the stored hash first (cheap) before calling equals (possibly expensive), as HashMap does.
 * - put returns the PREVIOUS value (or null), like Map.put.
 */
public final class Q2 {

    static final class MyHashMap<K, V> {
        private static final class Entry<K, V> {
            final K key;
            final int hash;
            V value;
            Entry<K, V> next;

            Entry(K key, int hash, V value, Entry<K, V> next) {
                this.key = key;
                this.hash = hash;
                this.value = value;
                this.next = next;
            }
        }

        @SuppressWarnings("unchecked")
        private final Entry<K, V>[] buckets = (Entry<K, V>[]) new Entry<?, ?>[16];

        private int indexFor(int hash) {
            return Math.floorMod(hash, buckets.length);
        }

        V put(K key, V value) {
            int hash = key.hashCode();
            int index = indexFor(hash);
            for (Entry<K, V> e = buckets[index]; e != null; e = e.next) {
                if (e.hash == hash && e.key.equals(key)) {
                    V old = e.value;
                    e.value = value;                       // existing key: replace
                    return old;
                }
            }
            buckets[index] = new Entry<>(key, hash, value, buckets[index]); // new key: add at the head
            return null;
        }

        V get(K key) {
            int hash = key.hashCode();
            for (Entry<K, V> e = buckets[indexFor(hash)]; e != null; e = e.next) {
                if (e.hash == hash && e.key.equals(key)) {
                    return e.value;
                }
            }
            return null;
        }
    }

    public static void main(String[] args) {
        MyHashMap<String, Integer> ages = new MyHashMap<>();
        ages.put("Alice", 30);
        ages.put("Bob", 25);
        System.out.println(ages.put("Alice", 31));   // 30 (the old value)
        System.out.println(ages.get("Alice"));       // 31
        System.out.println(ages.get("Carol"));       // null
        ages.put("Aa", 1);
        ages.put("BB", 2);                           // same hashCode as "Aa": same bucket
        System.out.println(ages.get("Aa") + " " + ages.get("BB")); // 1 2: equals tells them apart
    }
}
