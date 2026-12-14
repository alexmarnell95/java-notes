package algorithms.lrucache.questions.answers;

import java.util.HashMap;
import java.util.Map;

/**
 * Q3: Building it: a hash map plus a doubly linked list.
 *
 * The HASH MAP answers "where is key K?" in O(1), but has no idea of order.
 * The DOUBLY LINKED LIST keeps the usage order, and can move or remove a node in O(1), but only if you
 * already HAVE the node. Searching it would be O(n).
 * Together: the map gives you the node in O(1), and the list re-orders it in O(1). Everything is O(1).
 *
 *   map:  key -> node
 *   list: head <-> [most recent] <-> ... <-> [least recent] <-> tail   (sentinels)
 *
 * Remember:
 * - LRU cache = HashMap<K, Node> + doubly linked list. A classic interview question: be able to write it.
 * - The node must store its KEY too: when you evict the tail node, you need the key to remove it from the map.
 * - Sentinels avoid null checks (linked list Q6).
 */
public final class Q3 {

    static final class LruCache<K, V> {
        static final class Node<K, V> {
            final K key;
            V value;
            Node<K, V> prev;
            Node<K, V> next;

            Node(K key, V value) {
                this.key = key;
                this.value = value;
            }
        }

        private final int capacity;
        private final Map<K, Node<K, V>> map = new HashMap<>();
        private final Node<K, V> head = new Node<>(null, null);   // most recent side
        private final Node<K, V> tail = new Node<>(null, null);   // least recent side

        LruCache(int capacity) {
            this.capacity = capacity;
            head.next = tail;
            tail.prev = head;
        }

        V get(K key) {
            Node<K, V> node = map.get(key);
            if (node == null) {
                return null;
            }
            moveToFront(node);
            return node.value;
        }

        V put(K key, V value) {
            Node<K, V> node = map.get(key);
            if (node != null) {
                node.value = value;
                moveToFront(node);
                return null;
            }
            node = new Node<>(key, value);
            map.put(key, node);
            addFront(node);
            if (map.size() > capacity) {
                Node<K, V> lru = tail.prev;
                unlink(lru);
                map.remove(lru.key);                  // this is why the node keeps its key
                return lru.value;                     // the evicted value
            }
            return null;
        }

        int size() {
            return map.size();
        }

        /** The least recently used node, or null if empty. */
        Node<K, V> leastRecent() {
            return tail.prev == head ? null : tail.prev;
        }

        private void moveToFront(Node<K, V> node) {
            unlink(node);
            addFront(node);
        }

        private void addFront(Node<K, V> node) {
            node.prev = head;
            node.next = head.next;
            head.next.prev = node;
            head.next = node;
        }

        private void unlink(Node<K, V> node) {
            node.prev.next = node.next;
            node.next.prev = node.prev;
        }

        @Override
        public String toString() {
            StringBuilder sb = new StringBuilder("[");
            for (Node<K, V> n = head.next; n != tail; n = n.next) {
                sb.append(n.key).append(n.next != tail ? " " : "");
            }
            return sb.append("] (most recent first)").toString();
        }
    }

    public static void main(String[] args) {
        LruCache<String, Integer> cache = new LruCache<>(3);
        for (String key : new String[] {"A", "B", "C", "A", "D", "B"}) {
            if (cache.get(key) == null) {
                Integer evicted = cache.put(key, 0);
                System.out.println(key + " miss" + (evicted != null ? " (evicted one)" : "") + " -> " + cache);
            } else {
                System.out.println(key + " hit  -> " + cache);
            }
        }
        // D miss (evicted one) -> [D A C]; B miss (evicted one) -> [B D A]
    }
}
