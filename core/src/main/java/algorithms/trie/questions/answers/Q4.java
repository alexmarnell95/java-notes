package algorithms.trie.questions.answers;

import java.util.HashMap;
import java.util.Map;

/**
 * Q4: Any characters, prefix counts and delete.
 *
 * Map<Character, Node> children: works for any alphabet, and only uses memory for children that exist.
 * (Use a TreeMap for sorted iteration.)
 * PREFIX COUNTS: each node stores how many words pass through it. Insert adds 1 along the path and
 * delete subtracts 1. countWithPrefix just reads the count at the prefix's node: O(P), with no subtree walk.
 * DELETE: unmark isWord and decrement the counts along the path. A child whose count reaches 0 has no
 * words below it, so remove it from its parent's map. That frees the whole unused branch.
 *
 * Remember:
 * - Storing a little extra in each node (counts, sizes) turns subtree walks into O(1) reads.
 *   The same trick works for BSTs (tree Q4).
 * - Only decrement the counts if the word was actually present, or they go wrong.
 */
public final class Q4 {

    static final class Trie {
        static final class Node {
            final Map<Character, Node> children = new HashMap<>();
            int passCount;                // words in this subtree
            boolean isWord;
        }

        final Node root = new Node();

        boolean contains(String word) {
            Node node = find(word);
            return node != null && node.isWord;
        }

        void insert(String word) {
            if (contains(word)) {
                return;
            }
            Node node = root;
            node.passCount++;
            for (char c : word.toCharArray()) {
                node = node.children.computeIfAbsent(c, _ -> new Node());
                node.passCount++;
            }
            node.isWord = true;
        }

        Node find(String prefix) {
            Node node = root;
            for (char c : prefix.toCharArray()) {
                node = node.children.get(c);
                if (node == null) {
                    return null;
                }
            }
            return node;
        }

        int countWithPrefix(String prefix) {
            Node node = find(prefix);
            return node == null ? 0 : node.passCount;
        }

        boolean delete(String word) {
            if (!contains(word)) {
                return false;
            }
            Node node = root;
            node.passCount--;
            for (char c : word.toCharArray()) {
                Node child = node.children.get(c);
                if (--child.passCount == 0) {
                    node.children.remove(c);  // nothing left below: drop the whole branch
                    return true;
                }
                node = child;
            }
            node.isWord = false;
            return true;
        }
    }

    public static void main(String[] args) {
        Trie trie = new Trie();
        for (String w : new String[] {"café", "car", "cart", "C++", "cat"}) {
            trie.insert(w);
        }
        System.out.println("starting 'ca': " + trie.countWithPrefix("ca"));   // 4
        System.out.println("starting 'car': " + trie.countWithPrefix("car")); // 2
        trie.delete("cart");
        System.out.println("after deleting cart, 'car': " + trie.countWithPrefix("car") + ", contains car: " + trie.contains("car")); // 1, true
        System.out.println("'t' node removed: " + (trie.find("car").children.get('t') == null));  // true
        System.out.println("C++ found: " + trie.contains("C++"));             // true: any characters
    }
}
