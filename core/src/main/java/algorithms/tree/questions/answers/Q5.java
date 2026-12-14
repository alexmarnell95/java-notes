package algorithms.tree.questions.answers;

/**
 * Q5: BST delete.
 *
 * Find the node, then:
 *  1. LEAF: just remove it (the parent's link becomes null).
 *  2. ONE CHILD: replace the node with its child.
 *  3. TWO CHILDREN: find its in-order SUCCESSOR (the min of its right subtree: the next bigger value),
 *     copy that value into the node, then delete the successor from the right subtree. The successor
 *     has no left child, so that delete is case 1 or 2.
 *
 * The recursive "return the new subtree root" style (as in Q3's insert) means the parent re-links
 * itself automatically, with no parent pointers needed.
 *
 * Remember:
 * - Two children: replace the value with the successor (min of the right subtree) or predecessor (max
 *   of the left), then delete that node instead.
 * - Returning the (possibly new) subtree root from recursive calls avoids tracking parents.
 */
public final class Q5 {

    static Q1.Node delete(Q1.Node node, int value) {
        if (node == null) {
            return null;                                       // not found
        }
        if (value < node.value) {
            node.left = delete(node.left, value);
        } else if (value > node.value) {
            node.right = delete(node.right, value);
        } else {
            if (node.left == null) {
                return node.right;                             // case 1 or 2
            }
            if (node.right == null) {
                return node.left;                              // case 2
            }
            int successor = Q4.min(node.right);                // case 3
            Q1.Node replacement = new Q1.Node(successor, node.left, delete(node.right, successor));
            return replacement;
        }
        return node;
    }

    public static void main(String[] args) {
        Q3.Bst tree = new Q3.Bst();
        for (int v : new int[] {50, 30, 70, 20, 40, 60, 80}) {
            tree.insert(v);
        }
        tree.root = delete(tree.root, 20);                     // leaf
        System.out.println(Q4.toSortedList(tree.root) + " root " + tree.root.value);  // [30, 40, 50, 60, 70, 80] root 50
        tree.root = delete(tree.root, 30);                     // one child (40)
        System.out.println(Q4.toSortedList(tree.root) + " root " + tree.root.value);  // [40, 50, 60, 70, 80] root 50
        tree.root = delete(tree.root, 50);                     // two children: successor 60 replaces it
        System.out.println(Q4.toSortedList(tree.root) + " root " + tree.root.value);  // [40, 60, 70, 80] root 60
    }
}
