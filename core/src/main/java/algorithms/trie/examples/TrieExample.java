package algorithms.trie.examples;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * A trie (prefix tree): insert, contains and autocomplete. Each operation costs the word length.
 */
public final class TrieExample {

    private static final class Node {
        final Map<Character, Node> children = new TreeMap<>();   // TreeMap: sorted results
        boolean isWord;
    }

    private final Node root = new Node();

    void insert(String word) {
        Node node = root;
        for (char c : word.toCharArray()) {
            node = node.children.computeIfAbsent(c, _ -> new Node());
        }
        node.isWord = true;
    }

    boolean contains(String word) {
        Node node = find(word);
        return node != null && node.isWord;
    }

    List<String> autocomplete(String prefix) {
        List<String> out = new ArrayList<>();
        Node node = find(prefix);
        if (node != null) {
            collect(node, new StringBuilder(prefix), out);
        }
        return out;
    }

    private Node find(String prefix) {
        Node node = root;
        for (char c : prefix.toCharArray()) {
            node = node.children.get(c);
            if (node == null) {
                return null;
            }
        }
        return node;
    }

    private void collect(Node node, StringBuilder path, List<String> out) {
        if (node.isWord) {
            out.add(path.toString());
        }
        node.children.forEach((c, child) -> {
            path.append(c);
            collect(child, path, out);
            path.deleteCharAt(path.length() - 1);
        });
    }

    public static void main(String[] args) {
        TrieExample trie = new TrieExample();
        for (String w : new String[] {"apple", "app", "apply", "banana", "band"}) {
            trie.insert(w);
        }
        System.out.println(trie.contains("app") + " " + trie.contains("appl"));  // true false
        System.out.println(trie.autocomplete("app"));                            // [app, apple, apply]
        System.out.println(trie.autocomplete("ban"));                            // [banana, band]
    }
}
