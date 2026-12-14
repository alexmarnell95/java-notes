package algorithms.lrucache.examples;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Two LRU caches: the LinkedHashMap one-liner, and the HashMap + doubly linked list version (all O(1)).
 */
public final class LruCacheExample {

    /** The quick way. */
    static <K, V> Map<K, V> linkedHashMapLru(int capacity) {
        return new LinkedHashMap<>(16, 0.75f, true) {          // true = access order
            @Override
            protected boolean removeEldestEntry(Map.Entry<K, V> eldest) {
                return size() > capacity;
            }
        };
    }

    /** The from-scratch way. */
    static final class LruCache<K, V> {
        private final class Node {
            final K key;
            V value;
            Node prev;
            Node next;

            Node(K key, V value) {
                this.key = key;
                this.value = value;
            }
        }

        private final int capacity;
        private final Map<K, Node> map = new HashMap<>();
        private final Node head = new Node(null, null);       // most recently used side
        private final Node tail = new Node(null, null);       // least recently used side

        LruCache(int capacity) {
            this.capacity = capacity;
            head.next = tail;
            tail.prev = head;
        }

        V get(K key) {
            Node node = map.get(key);
            if (node == null) {
                return null;
            }
            unlink(node);
            addFront(node);
            return node.value;
        }

        void put(K key, V value) {
            Node node = map.get(key);
            if (node != null) {
                node.value = value;
                unlink(node);
            } else {
                node = new Node(key, value);
                map.put(key, node);
                if (map.size() > capacity) {
                    Node lru = tail.prev;
                    unlink(lru);
                    map.remove(lru.key);
                }
            }
            addFront(node);
        }

        private void addFront(Node node) {
            node.prev = head;
            node.next = head.next;
            head.next.prev = node;
            head.next = node;
        }

        private void unlink(Node node) {
            node.prev.next = node.next;
            node.next.prev = node.prev;
        }
    }

    public static void main(String[] args) {
        Map<String, Integer> quick = linkedHashMapLru(2);
        quick.put("a", 1);
        quick.put("b", 2);
        quick.get("a");                 // a is now most recent
        quick.put("c", 3);              // evicts b
        System.out.println(quick.keySet());   // [a, c]

        LruCache<String, Integer> cache = new LruCache<>(2);
        cache.put("a", 1);
        cache.put("b", 2);
        cache.get("a");
        cache.put("c", 3);              // evicts b
        System.out.println(cache.get("b") + " " + cache.get("a") + " " + cache.get("c"));  // null 1 3
    }
}
