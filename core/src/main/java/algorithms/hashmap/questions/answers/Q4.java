package algorithms.hashmap.questions.answers;

import java.util.Objects;

/**
 * Q4: Load factor and resizing.
 *
 * LOAD FACTOR = size / number of buckets. As it grows, the chains get longer and lookups get slower.
 * HashMap's default threshold is 0.75: when size exceeds capacity * 0.75, the bucket array doubles.
 *
 * Every entry must be REHASHED because its bucket is hash % capacity, and the capacity has changed. An
 * entry in bucket 5 of 16 might belong in bucket 5 or 21 of 32.
 *
 * put stays O(1) AMORTISED: a resize costs O(n), but it happens after n/2 cheap puts, and the capacity
 * doubles each time (the same argument as ArrayList, queue Q5).
 *
 * Initial capacity: if you know you'll store 1,000,000 entries, starting at 16 means about 17 resizes,
 * rehashing everything each time. HashMap.newHashMap(1_000_000) (Java 19+) sizes it once, correctly
 * allowing for the load factor.
 *
 * Remember:
 * - Default capacity 16, load factor 0.75, doubles on resize.
 * - Use HashMap.newHashMap(expectedSize) when you know the size. new HashMap<>(n) is NOT the same:
 *   it resizes again at 0.75n.
 * - Resizing pauses a single put for O(n). Pre-size maps in latency-sensitive code.
 */
public final class Q4 {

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

        private static final double LOAD_FACTOR = 0.75;
        private Entry<K, V>[] buckets = newTable(16);
        private int size;
        int resizes;

        @SuppressWarnings("unchecked")
        private static <K, V> Entry<K, V>[] newTable(int capacity) {
            return (Entry<K, V>[]) new Entry<?, ?>[capacity];
        }

        private static int indexFor(Object key, int capacity) {
            return Math.floorMod(Objects.hashCode(key), capacity);
        }

        V put(K key, V value) {
            int index = indexFor(key, buckets.length);
            for (Entry<K, V> e = buckets[index]; e != null; e = e.next) {
                if (Objects.equals(e.key, key)) {
                    V old = e.value;
                    e.value = value;
                    return old;
                }
            }
            buckets[index] = new Entry<>(key, value, buckets[index]);
            if (++size > buckets.length * LOAD_FACTOR) {
                resize();
            }
            return null;
        }

        private void resize() {
            Entry<K, V>[] old = buckets;
            buckets = newTable(old.length * 2);
            for (Entry<K, V> head : old) {
                Entry<K, V> e = head;
                while (e != null) {
                    Entry<K, V> next = e.next;
                    int index = indexFor(e.key, buckets.length);   // rehash into the bigger table
                    e.next = buckets[index];
                    buckets[index] = e;
                    e = next;
                }
            }
            resizes++;
        }

        V get(K key) {
            for (Entry<K, V> e = buckets[indexFor(key, buckets.length)]; e != null; e = e.next) {
                if (Objects.equals(e.key, key)) {
                    return e.value;
                }
            }
            return null;
        }

        int capacity() {
            return buckets.length;
        }
    }

    public static void main(String[] args) {
        MyHashMap<Integer, String> map = new MyHashMap<>();
        for (int i = 1; i <= 100; i++) {
            map.put(i, "value-" + i);
            if (i == 12 || i == 13 || i == 25 || i == 100) {
                System.out.println("size " + i + " -> capacity " + map.capacity());
            }
        }
        // size 12 -> 16, size 13 -> 32 (12 = 16 * 0.75 was the limit), 25 -> 64, 100 -> 256
        System.out.println("resizes: " + map.resizes + ", get(77) = " + map.get(77)); // 4, value-77
    }
}
