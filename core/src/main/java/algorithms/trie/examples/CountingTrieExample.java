package algorithms.trie.examples;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Tries with a number in each node.
 *
 * - `through` = how many entries pass through (or end at) this node. "How many start with X?" is then just a lookup: O(length).
 * - DELETE: take 1 off along the path. When a child reaches 0, nothing else uses it, so cut it off with everything below it.
 *   Check the entry exists first, or the counts go wrong.
 * - `sold` = a score for the entry that ends here. For "the top k with this prefix", collect them all and sort by score, with
 *   ties in alphabetical order. (With huge tries, use a PriorityQueue of size k.)
 */
public final class CountingTrieExample {

    private static final class Node {
        final Map<Character, Node> children = new TreeMap<>();
        int through;
        int sold;                                          // 0 = no product ends here
    }

    record Product(String name, int sold) {
    }

    private final Node root = new Node();

    void sell(String name) {
        boolean isNew = !contains(name);                   // only a NEW product changes the `through` counts
        Node node = root;
        for (char c : name.toCharArray()) {
            node = node.children.computeIfAbsent(c, _ -> new Node());
            if (isNew) {
                node.through++;
            }
        }
        node.sold++;
    }

    private Node find(String prefix) {
        Node node = root;
        for (int i = 0; i < prefix.length() && node != null; i++) {
            node = node.children.get(prefix.charAt(i));
        }
        return node;
    }

    boolean contains(String name) {
        Node node = find(name);
        return node != null && node.sold > 0;
    }

    int countStartingWith(String prefix) {
        Node node = find(prefix);
        return node == null ? 0 : node.through;
    }

    boolean discontinue(String name) {
        if (!contains(name)) {
            return false;
        }
        Node node = root;
        for (char c : name.toCharArray()) {
            Node child = node.children.get(c);
            if (--child.through == 0) {
                node.children.remove(c);                   // nobody else uses this branch
                return true;
            }
            node = child;
        }
        node.sold = 0;                                     // other names continue below, so keep the node
        return true;
    }

    List<Product> bestSellers(String prefix, int k) {
        List<Product> found = new ArrayList<>();
        Node start = find(prefix);
        if (start != null) {
            collect(start, new StringBuilder(prefix), found);
        }
        found.sort(Comparator.comparingInt(Product::sold).reversed().thenComparing(Product::name));
        return found.subList(0, Math.min(k, found.size())); // there may be fewer than k
    }

    private void collect(Node node, StringBuilder path, List<Product> found) {
        if (node.sold > 0) {
            found.add(new Product(path.toString(), node.sold));
        }
        node.children.forEach((c, child) -> {
            path.append(c);                                // choose, explore, un-choose
            collect(child, path, found);
            path.deleteCharAt(path.length() - 1);
        });
    }

    public static void main(String[] args) {
        CountingTrieExample shop = new CountingTrieExample();
        for (String name : "pen pencil pen paper pen pencil peg".split(" ")) {
            shop.sell(name);
        }
        System.out.println(shop.countStartingWith("pe") + " " + shop.countStartingWith("x")); // 3 0: pen, pencil, peg
        System.out.println(shop.bestSellers("pe", 2));     // [Product[name=pen, sold=3], Product[name=pencil, sold=2]]

        System.out.println(shop.discontinue("pen"));       // true
        System.out.println(shop.contains("pen") + " " + shop.contains("pencil")); // false true
        System.out.println(shop.countStartingWith("pe"));  // 2
        System.out.println(shop.discontinue("pen"));       // false: already gone
    }
}
