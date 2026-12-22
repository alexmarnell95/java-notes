package algorithms.hashmap.examples;

import java.util.Objects;

/**
 * A hash map with separate chaining and resizing: average O(1) get/put/remove.
 * Power-of-two capacity, hash spreading, load factor 0.75, null keys allowed.
 */
public final class MyHashMap<K, V> {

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

    private Entry<K, V>[] table = newTable(16);
    private int size;

    @SuppressWarnings("unchecked")
    private static <K, V> Entry<K, V>[] newTable(int capacity) {
        return (Entry<K, V>[]) new Entry<?, ?>[capacity];
    }

    private static int hash(Object key) {
        int h = Objects.hashCode(key);
        return h ^ (h >>> 16);                           // spread high bits into low bits
    }

    public V put(K key, V value) {
        int hash = hash(key);
        int index = hash & (table.length - 1);
        for (Entry<K, V> e = table[index]; e != null; e = e.next) {
            if (e.hash == hash && Objects.equals(e.key, key)) {
                V old = e.value;
                e.value = value;
                return old;
            }
        }
        table[index] = new Entry<>(key, hash, value, table[index]);
        if (++size > table.length * 3 / 4) {
            resize();
        }
        return null;
    }

    public V get(K key) {
        Entry<K, V> entry = find(key);
        return entry == null ? null : entry.value;
    }

    /** get() can't tell "missing" from "there, with a null value". This can. */
    public boolean containsKey(K key) {
        return find(key) != null;
    }

    private Entry<K, V> find(K key) {
        int hash = hash(key);
        for (Entry<K, V> e = table[hash & (table.length - 1)]; e != null; e = e.next) {
            if (e.hash == hash && Objects.equals(e.key, key)) {
                return e;
            }
        }
        return null;
    }

    public V remove(K key) {
        int hash = hash(key);
        int index = hash & (table.length - 1);
        Entry<K, V> previous = null;
        for (Entry<K, V> e = table[index]; e != null; previous = e, e = e.next) {
            if (e.hash == hash && Objects.equals(e.key, key)) {
                if (previous == null) {
                    table[index] = e.next;
                } else {
                    previous.next = e.next;
                }
                size--;
                return e.value;
            }
        }
        return null;
    }

    public int size() {
        return size;
    }

    private void resize() {
        Entry<K, V>[] old = table;
        table = newTable(old.length * 2);
        for (Entry<K, V> head : old) {
            for (Entry<K, V> e = head; e != null; ) {
                Entry<K, V> next = e.next;
                int index = e.hash & (table.length - 1);
                e.next = table[index];
                table[index] = e;
                e = next;
            }
        }
    }

    public static void main(String[] args) {
        MyHashMap<String, Integer> map = new MyHashMap<>();
        for (int i = 0; i < 1000; i++) {
            map.put("key" + i, i);
        }
        System.out.println(map.get("key500") + " size " + map.size());   // 500 size 1000
        map.remove("key500");
        System.out.println(map.get("key500") + " size " + map.size());   // null size 999
    }
}
