package algorithms.tree.questions.answers;

/**
 * Q7: Lowest common ancestor in a BST.
 *
 * The LCA is the deepest node that has both values in its subtree. In a BST, start at the root:
 * - both values are smaller -> the LCA is in the left subtree
 * - both are bigger         -> it's in the right subtree
 * - otherwise they SPLIT here (or one of them IS this node) -> this is the LCA
 * O(height) time, O(1) memory (a loop, no recursion).
 *
 * Remember:
 * - In a BST, use the ordering to decide which way to go, rather than searching both subtrees.
 * - In a plain binary tree (no ordering), the LCA needs a full recursive search: O(n).
 */
public final class Q7 {

    static int lowestCommonAncestor(Q1.Node root, int a, int b) {
        Q1.Node node = root;
        while (node != null) {
            if (a < node.value && b < node.value) {
                node = node.left;
            } else if (a > node.value && b > node.value) {
                node = node.right;
            } else {
                return node.value;            // they split here
            }
        }
        throw new IllegalArgumentException("empty tree");
    }

    public static void main(String[] args) {
        Q1.Node root = Q1.sampleTree();      // 8 / (3: 1, 6) (10: -, 14)
        System.out.println(lowestCommonAncestor(root, 1, 6));    // 3
        System.out.println(lowestCommonAncestor(root, 1, 14));   // 8
        System.out.println(lowestCommonAncestor(root, 10, 14));  // 10 (a node is its own ancestor)
    }
}
