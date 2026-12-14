package algorithms.tree.questions.answers;

import java.util.TreeMap;

/**
 * Q8: Balanced trees and TreeMap.
 *
 * BALANCED: for every node, the heights of its left and right subtrees differ by at most 1 (the AVL
 * definition). A balanced tree's height is O(log n), so every operation is O(log n). An unbalanced tree
 * can degrade to O(n) (Q3).
 *
 * SELF-BALANCING trees fix their shape after each insert or delete, using ROTATIONS:
 *  - RED-BLACK tree: looser balance and fewer rotations. Used by TreeMap, TreeSet, and HashMap's tree bins.
 *  - AVL tree: stricter balance, so lookups are a little faster and inserts a little slower.
 *  (Also B-trees, used in databases and file systems: many keys per node, matched to disk pages.)
 *
 * Remember:
 * - Need sorted keys, ranges, or "nearest key"? TreeMap: O(log n) for everything.
 *   Only exact lookups? HashMap: O(1).
 * - floorKey (<=), ceilingKey (>=), lowerKey (<), higherKey (>), headMap/tailMap/subMap give ranges.
 *   They're very handy for price levels in order books.
 */
public final class Q8 {

    /** Returns the height if balanced, or -2 as soon as any subtree is unbalanced (one pass, O(n)). */
    private static int checkedHeight(Q1.Node node) {
        if (node == null) {
            return -1;
        }
        int left = checkedHeight(node.left);
        int right = checkedHeight(node.right);
        if (left == -2 || right == -2 || Math.abs(left - right) > 1) {
            return -2;
        }
        return 1 + Math.max(left, right);
    }

    static boolean isBalanced(Q1.Node root) {
        return checkedHeight(root) != -2;
    }

    public static void main(String[] args) {
        System.out.println("sample tree balanced: " + isBalanced(Q1.sampleTree()));   // true
        Q3.Bst chain = new Q3.Bst();
        for (int v = 1; v <= 5; v++) {
            chain.insert(v);
        }
        System.out.println("1..5 inserted in order balanced: " + isBalanced(chain.root)); // false

        TreeMap<Integer, String> asks = new TreeMap<>();     // price -> order (a red-black tree)
        asks.put(101, "order-A");
        asks.put(105, "order-B");
        asks.put(110, "order-C");
        System.out.println("best ask:                " + asks.firstEntry());     // 101=order-A
        System.out.println("highest price <= 107:    " + asks.floorKey(107));    // 105
        System.out.println("lowest price >= 102:     " + asks.ceilingKey(102));  // 105
        System.out.println("prices below 106:        " + asks.headMap(106));     // {101=order-A, 105=order-B}
    }
}
