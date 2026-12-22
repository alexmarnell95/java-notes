package algorithms.trie.examples;

/**
 * A trie (prefix tree): each step down is one letter, and words that start the same share a path. With "to", "tea" and "ten":
 *
 *   root - t - o*          * = a word ends here
 *            \ e - a*
 *                \ n*
 *
 * Without the end-of-word mark, "te" would look like a word just because it's on the way to "tea".
 *
 * insert, contains and startsWith cost O(length of the word), however many words there are. A HashSet is as fast for exact words
 * and uses less memory, but can't find everything that starts with "te" without checking every word.
 *
 * Children in an ARRAY: fastest, but only for a small fixed alphabet, and 26 slots per node even if one is used. TrieExample
 * uses a MAP: any characters, and only what's needed.
 */
public final class ArrayTrieExample {

    private static final class Node {
        final Node[] children = new Node[10];             // the digits 0 to 9
        boolean endsHere;
    }

    private final Node root = new Node();

    void insert(String digits) {
        Node node = root;
        for (char c : digits.toCharArray()) {
            int i = c - '0';                              // '0' -> 0 ... '9' -> 9
            if (node.children[i] == null) {
                node.children[i] = new Node();
            }
            node = node.children[i];
        }
        node.endsHere = true;
    }

    private Node find(String digits) {
        Node node = root;
        for (char c : digits.toCharArray()) {
            node = node.children[c - '0'];
            if (node == null) {
                return null;                              // the path stops here
            }
        }
        return node;
    }

    boolean contains(String digits) {
        Node node = find(digits);
        return node != null && node.endsHere;             // the path exists AND a number ends there
    }

    boolean startsWith(String digits) {
        return find(digits) != null;                      // the path exists
    }

    public static void main(String[] args) {
        ArrayTrieExample codes = new ArrayTrieExample();
        codes.insert("0161");
        codes.insert("020");
        System.out.println(codes.contains("020") + " " + codes.contains("02"));     // true false
        System.out.println(codes.startsWith("016") + " " + codes.startsWith("09")); // true false
    }
}
