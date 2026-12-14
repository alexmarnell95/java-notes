package algorithms.tree.questions.answers;

/**
 * Q6: Validate a BST.
 *
 * Wrong: checking only left.value < node.value < right.value. This tree passes that check at every
 * node, but it's not a BST, because 12 is in 10's LEFT subtree, yet 12 > 10:
 *         10
 *        /  \
 *       5    15
 *        \
 *         12
 *
 * Right: pass down the allowed RANGE (min, max). Going left, the current value becomes the new max.
 * Going right, it becomes the new min. Every node must fit inside the range set by ALL its ancestors.
 * (Alternative: an in-order traversal must be strictly increasing.)
 *
 * Remember:
 * - The BST rule applies to whole SUBTREES, not just to direct children.
 * - Use long bounds (or nullable Integers), so nodes holding Integer.MIN_VALUE/MAX_VALUE still work.
 */
public final class Q6 {

    static boolean naiveCheck(Q1.Node node) {
        if (node == null) {
            return true;
        }
        if (node.left != null && node.left.value >= node.value) {
            return false;
        }
        if (node.right != null && node.right.value <= node.value) {
            return false;
        }
        return naiveCheck(node.left) && naiveCheck(node.right);
    }

    static boolean isValidBst(Q1.Node node) {
        return isValid(node, Long.MIN_VALUE, Long.MAX_VALUE);
    }

    private static boolean isValid(Q1.Node node, long min, long max) {
        if (node == null) {
            return true;
        }
        if (node.value <= min || node.value >= max) {
            return false;
        }
        return isValid(node.left, min, node.value) && isValid(node.right, node.value, max);
    }

    public static void main(String[] args) {
        Q1.Node tricky = new Q1.Node(10,
                new Q1.Node(5, null, new Q1.Node(12)),
                new Q1.Node(15));
        System.out.println("naive check:  " + naiveCheck(tricky));          // true (wrong!)
        System.out.println("range check:  " + isValidBst(tricky));          // false
        System.out.println("sample tree:  " + isValidBst(Q1.sampleTree())); // true
    }
}
