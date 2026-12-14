package algorithms.tree.questions.answers;

/**
 * Q1: Tree vocabulary: size and height.
 *
 * ROOT: the top node (8). LEAF: a node with no children (1, 6, 14). PARENT/CHILD: 3 is 6's parent.
 * DEPTH of a node: the number of edges from the root (the root's depth is 0, and 6's is 2).
 * HEIGHT of a tree: the number of edges on the longest root-to-leaf path. This tree's height is 2.
 * (Some books count nodes instead, giving 3. Say which one you mean.)
 * BINARY TREE: each node has at most 2 children (left, right).
 * BINARY SEARCH TREE (BST): a binary tree where, for EVERY node, everything in its left subtree is
 * smaller and everything in its right subtree is bigger (Q3).
 *
 * Recursion fits naturally, because each child is itself the root of a smaller tree:
 *   size(node)   = 0 if null, else 1 + size(left) + size(right)
 *   height(node) = -1 if null (so that a leaf has height 0), else 1 + max(height(left), height(right))
 *
 * Remember:
 * - Most tree algorithms are "handle this node, then recurse into left and right", with null as the base case.
 * - Height decides the cost of most tree operations.
 */
public final class Q1 {

    static final class Node {
        final int value;
        Node left;
        Node right;

        Node(int value, Node left, Node right) {
            this.value = value;
            this.left = left;
            this.right = right;
        }

        Node(int value) {
            this(value, null, null);
        }
    }

    static Node sampleTree() {
        return new Node(8,
                new Node(3, new Node(1), new Node(6)),
                new Node(10, null, new Node(14)));
    }

    static int size(Node node) {
        return node == null ? 0 : 1 + size(node.left) + size(node.right);
    }

    static int height(Node node) {
        return node == null ? -1 : 1 + Math.max(height(node.left), height(node.right));
    }

    public static void main(String[] args) {
        Node root = sampleTree();
        System.out.println("size   " + size(root));     // 6
        System.out.println("height " + height(root));   // 2
    }
}
