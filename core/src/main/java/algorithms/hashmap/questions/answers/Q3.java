package algorithms.hashmap.questions.answers;

import java.util.Objects;

/**
 * Q3: remove, size and null keys.
 *
 * remove: the same as removing from a linked list (linked list Q2): keep `previous`, and re-link
 * around the entry.
 * null key: Objects.hashCode(null) is 0, so it always lands in bucket 0, and Objects.equals handles
 * the comparison. (java.util.HashMap does the same.)
 *
 * get(key) == null is ambiguous: either the key is missing, OR it's present with the value null. That's
 * why containsKey exists. (Map.getOrDefault and Map.of avoid the question differently: Map.of forbids
 * nulls entirely.)
 *
 * Remember:
 * - HashMap allows one null key and null values. ConcurrentHashMap, Map.of and TreeMap (with natural
 *   ordering) don't allow null keys.
 * - Use containsKey to tell "missing" from "mapped to null".
 */
public final class Q3 {

    static final class MyHashMap<K, V> {
        private static final class Entry<K, V> {
            final K key;
            V value;
            Entry<K, V> next;

            Entry(K key, V value, Entry<K, V> next) {
                this.key = key;
                this.value = value;
                this.next = next;
            }
        }

        @SuppressWarnings("unchecked")
        private final Entry<K, V>[] buckets = (Entry<K, V>[]) new Entry<?, ?>[16];
        private int size;

        private int indexFor(Object key) {
            return Math.floorMod(Objects.hashCode(key), buckets.length);  // null -> 0
        }

        private Entry<K, V> find(Object key) {
            for (Entry<K, V> e = buckets[indexFor(key)]; e != null; e = e.next) {
                if (Objects.equals(e.key, key)) {
                    return e;
                }
            }
            return null;
        }

        V put(K key, V value) {
            Entry<K, V> existing = find(key);
            if (existing != null) {
                V old = existing.value;
                existing.value = value;
                return old;
            }
            int index = indexFor(key);
            buckets[index] = new Entry<>(key, value, buckets[index]);
            size++;
            return null;
        }

        V get(K key) {
            Entry<K, V> e = find(key);
            return e == null ? null : e.value;
        }

        boolean containsKey(K key) {
            return find(key) != null;
        }

        V remove(K key) {
            int index = indexFor(key);
            Entry<K, V> previous = null;
            for (Entry<K, V> e = buckets[index]; e != null; previous = e, e = e.next) {
                if (Objects.equals(e.key, key)) {
                    if (previous == null) {
                        buckets[index] = e.next;
                    } else {
                        previous.next = e.next;
                    }
                    size--;
                    return e.value;
                }
            }
            return null;
        }

        int size() {
            return size;
        }
    }

    public static void main(String[] args) {
        MyHashMap<String, String> map = new MyHashMap<>();
        map.put("a", "apple");
        map.put(null, "null key works");
        map.put("nothing", null);
        System.out.println(map.get(null) + ", size " + map.size());                  // null key works, size 3
        System.out.println("get(nothing)=" + map.get("nothing") + " containsKey=" + map.containsKey("nothing")); // null true
        System.out.println("get(missing)=" + map.get("missing") + " containsKey=" + map.containsKey("missing")); // null false
        System.out.println("removed " + map.remove("a") + ", size " + map.size());   // removed apple, size 2
    }
}
