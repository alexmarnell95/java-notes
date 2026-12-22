package algorithms.tree.examples;

import java.util.ArrayList;
import java.util.List;

/**
 * Using the ordering of a binary search tree (left < node < right) to answer questions without visiting everything.
 *
 * - Smallest: keep going left. Largest: keep going right. O(height).
 * - In-order gives sorted order, because it visits everything smaller, then the node, then everything bigger.
 * - Going down from the root, the first node BETWEEN two values is their lowest common ancestor: it's where their paths split.
 * - VALID? Comparing each node only with its own children isn't enough: a grandchild can be on the wrong side of the root. Pass
 *   down the range each subtree must stay inside.
 */
public final class BstQueriesExample {

    static final class Node {
        final int value;
        Node left;
        Node right;

        Node(int value) {
            this.value = value;
        }
    }

    static Node insert(Node node, int value) {
        if (node == null) {
            return new Node(value);
        }
        if (value < node.value) {
            node.left = insert(node.left, value);
        } else if (value > node.value) {
            node.right = insert(node.right, value);
        }
        return node;                                       // a duplicate changes nothing
    }

    static Node of(int... values) {
        Node root = null;
        for (int value : values) {
            root = insert(root, value);
        }
        return root;
    }

    static int smallest(Node root) {
        Node node = root;
        while (node.left != null) {
            node = node.left;
        }
        return node.value;
    }

    /** The k largest, biggest first: in-order backwards (right, node, left), stopping as soon as there are enough. */
    static void largest(Node node, int k, List<Integer> out) {
        if (node == null || out.size() == k) {
            return;
        }
        largest(node.right, k, out);
        if (out.size() < k) {
            out.add(node.value);
            largest(node.left, k, out);
        }
    }

    /** All the values from low to high, skipping subtrees that can't contain any. */
    static void between(Node node, int low, int high, List<Integer> out) {
        if (node == null) {
            return;
        }
        if (node.value > low) {
            between(node.left, low, high, out);
        }
        if (node.value >= low && node.value <= high) {
            out.add(node.value);
        }
        if (node.value < high) {
            between(node.right, low, high, out);
        }
    }

    static Node commonAncestor(Node root, int a, int b) {
        Node node = root;
        while (node != null) {
            if (a < node.value && b < node.value) {
                node = node.left;                          // both on the left
            } else if (a > node.value && b > node.value) {
                node = node.right;                         // both on the right
            } else {
                return node;                               // they split here (or one of them IS this node)
            }
        }
        return null;
    }

    /** null = no limit on that side. (Using long with MIN_VALUE and MAX_VALUE works too.) */
    static boolean isValid(Node node, Integer above, Integer below) {
        if (node == null) {
            return true;
        }
        if (above != null && node.value <= above || below != null && node.value >= below) {
            return false;
        }
        return isValid(node.left, above, node.value) && isValid(node.right, node.value, below);
    }

    public static void main(String[] args) {
        Node root = of(20, 9, 25, 5, 12, 11, 14);
        System.out.println(smallest(root));                       // 5
        List<Integer> out = new ArrayList<>();
        largest(root, 3, out);
        System.out.println(out);                                  // [25, 20, 14]
        out.clear();
        between(root, 9, 13, out);
        System.out.println(out);                                  // [9, 11, 12]
        System.out.println(commonAncestor(root, 5, 14).value + " " + commonAncestor(root, 11, 12).value); // 9 12
        System.out.println(isValid(root, null, null));            // true

        Node wrong = of(20, 9, 25);
        wrong.right.left = new Node(3);                           // less than 25, but also less than 20
        System.out.println(isValid(wrong, null, null));           // false
    }
}
