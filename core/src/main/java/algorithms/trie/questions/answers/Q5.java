package algorithms.trie.questions.answers;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Q5: Autocomplete ranked by popularity.
 *
 * Store a search COUNT at each word node instead of a boolean. suggest() collects every (word, count)
 * below the prefix node, sorts them by count (highest first, then alphabetically to break ties), and
 * keeps the first k.
 *
 * Collecting everything is fine for a small subtree. For huge ones, keep a size-k min-heap while
 * walking (see heap Q6), or cache the top-k list in each node. That's what real search boxes do,
 * because they must answer on every keystroke.
 *
 * Remember:
 * - Top-k = sort by score and limit, or use a size-k heap for big inputs.
 * - Break ties deterministically (here alphabetically), or the results change from run to run.
 */
public final class Q5 {

    static final class Node {
        final Map<Character, Node> children = new TreeMap<>();
        int searches;                         // 0 = not a word
    }

    record Suggestion(String word, int searches) {
    }

    private final Node root = new Node();

    void recordSearch(String word) {
        Node node = root;
        for (char c : word.toCharArray()) {
            node = node.children.computeIfAbsent(c, _ -> new Node());
        }
        node.searches++;
    }

    List<Suggestion> suggest(String prefix, int k) {
        Node node = root;
        for (char c : prefix.toCharArray()) {
            node = node.children.get(c);
            if (node == null) {
                return List.of();
            }
        }
        List<Suggestion> all = new ArrayList<>();
        collect(node, new StringBuilder(prefix), all);
        all.sort(Comparator.comparingInt(Suggestion::searches).reversed().thenComparing(Suggestion::word));
        return all.subList(0, Math.min(k, all.size()));
    }

    private void collect(Node node, StringBuilder path, List<Suggestion> out) {
        if (node.searches > 0) {
            out.add(new Suggestion(path.toString(), node.searches));
        }
        for (Map.Entry<Character, Node> e : node.children.entrySet()) {
            path.append(e.getKey());
            collect(e.getValue(), path, out);
            path.deleteCharAt(path.length() - 1);
        }
    }

    public static void main(String[] args) {
        Q5 autocomplete = new Q5();
        String log = "java javascript java jvm java javadoc javascript jvm jakarta java kotlin";
        for (String search : log.split(" ")) {
            autocomplete.recordSearch(search);
        }
        System.out.println(autocomplete.suggest("ja", 3));
        // java (4), javascript (2), jakarta (1): javadoc also has 1, but jakarta sorts first
        System.out.println(autocomplete.suggest("jv", 3));   // [jvm (2)]
        System.out.println(autocomplete.suggest("x", 3));    // []
    }
}
