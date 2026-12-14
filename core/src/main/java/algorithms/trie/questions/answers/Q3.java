package algorithms.trie.questions.answers;

import java.util.ArrayList;
import java.util.List;

/**
 * Q3: Prefix search and autocomplete.
 *
 * startsWith: walk the prefix. If the path exists, some word starts with it.
 * wordsWithPrefix: walk to the prefix's node, then do a DFS below it, collecting every isWord node.
 * Visiting the children in index order (a..z) gives alphabetical order for free.
 * Cost: O(P + the size of the subtree below the prefix).
 *
 * Remember:
 * - Autocomplete = find the prefix node, then collect the words in its subtree.
 * - Build the words with a StringBuilder: append before recursing, delete after (backtracking, as in
 *   recursion Q5).
 */
public final class Q3 {

    static boolean startsWith(Q2.Trie trie, String prefix) {
        return trie.find(prefix) != null;
    }

    static List<String> wordsWithPrefix(Q2.Trie trie, String prefix) {
        List<String> results = new ArrayList<>();
        Q2.Trie.Node start = trie.find(prefix);
        if (start != null) {
            collect(start, new StringBuilder(prefix), results);
        }
        return results;
    }

    private static void collect(Q2.Trie.Node node, StringBuilder path, List<String> results) {
        if (node.isWord) {
            results.add(path.toString());
        }
        for (int i = 0; i < 26; i++) {
            if (node.children[i] != null) {
                path.append((char) ('a' + i));
                collect(node.children[i], path, results);
                path.deleteCharAt(path.length() - 1);
            }
        }
    }

    public static void main(String[] args) {
        Q2.Trie trie = new Q2.Trie();
        for (String w : new String[] {"tea", "ten", "to", "tension", "ted", "inn", "in"}) {
            trie.insert(w);
        }
        System.out.println(startsWith(trie, "te") + " " + startsWith(trie, "x"));   // true false
        System.out.println(wordsWithPrefix(trie, "te"));    // [tea, ted, ten, tension]
        System.out.println(wordsWithPrefix(trie, "in"));    // [in, inn]
        System.out.println(wordsWithPrefix(trie, "z"));     // []
    }
}
