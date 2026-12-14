package algorithms.trie.questions.answers;

/**
 * Q2: Insert and contains.
 *
 * Each node has 26 child slots, one per letter: children[c - 'a']. Insert walks down, creating missing
 * nodes, and marks the last one isWord. Contains walks down, and fails if a child is missing.
 *
 * isWord is needed because the path existing isn't enough. After inserting "cart", the path c-a-r
 * exists, but "car" was never inserted. Only nodes where an inserted word ENDS are marked.
 *
 * Remember:
 * - The array of 26 children is fast (direct index), but wastes memory when most slots are empty.
 *   Use a Map for large or unknown alphabets (Q4).
 * - c - 'a' turns 'a'..'z' into 0..25.
 */
public final class Q2 {

    static final class Trie {
        static final class Node {
            final Node[] children = new Node[26];
            boolean isWord;
        }

        final Node root = new Node();

        void insert(String word) {
            Node node = root;
            for (char c : word.toCharArray()) {
                int i = c - 'a';
                if (node.children[i] == null) {
                    node.children[i] = new Node();
                }
                node = node.children[i];
            }
            node.isWord = true;
        }

        /** The node at the end of the path, or null if the path doesn't exist. */
        Node find(String prefix) {
            Node node = root;
            for (char c : prefix.toCharArray()) {
                node = node.children[c - 'a'];
                if (node == null) {
                    return null;
                }
            }
            return node;
        }

        boolean contains(String word) {
            Node node = find(word);
            return node != null && node.isWord;
        }
    }

    public static void main(String[] args) {
        Trie trie = new Trie();
        for (String w : new String[] {"car", "cart", "cat", "dog"}) {
            trie.insert(w);
        }
        System.out.println(trie.contains("cart"));   // true
        System.out.println(trie.contains("ca"));     // false: a path, but not a word
        System.out.println(trie.contains("cow"));    // false

        Trie onlyCart = new Trie();
        onlyCart.insert("cart");
        System.out.println(onlyCart.contains("car")); // false: this is why isWord exists
    }
}
