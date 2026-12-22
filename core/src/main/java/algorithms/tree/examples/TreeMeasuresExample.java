package algorithms.tree.examples;

/**
 * Words: the ROOT is at the top. A LEAF has no children. DEPTH = edges from the root down to a node. HEIGHT = edges on the
 * longest path from a node down to a leaf. BINARY TREE: at most two children each. BINARY SEARCH TREE: everything in the left
 * subtree is smaller, and everything in the right subtree is bigger.
 *
 * Most tree methods have the same shape: an answer for null, then combine the answers for left and right.
 *
 * BALANCED: at every node, the two sides' heights differ by at most 1. The height is then about log2(n), and searches are
 * O(log n). Insert sorted values into a plain BST and you get a "stick" with height n - 1 and O(n) searches. Self-balancing
 * trees (red-black, which TreeMap uses, and AVL) rearrange themselves on every insert to prevent it.
 */
public final class TreeMeasuresExample {

    record Node(char value, Node left, Node right) {
    }

    static Node leaf(char value) {
        return new Node(value, null, null);
    }

    static int size(Node n) {
        return n == null ? 0 : 1 + size(n.left()) + size(n.right());
    }

    static int height(Node n) {
        return n == null ? -1 : 1 + Math.max(height(n.left()), height(n.right())); // -1 makes a leaf's height 0
    }

    static int leaves(Node n) {
        if (n == null) {
            return 0;
        }
        return n.left() == null && n.right() == null ? 1 : leaves(n.left()) + leaves(n.right());
    }

    /**
     * Calling height() at every node would be O(n^2) on a stick. Instead, go down once: each call returns its height, or a
     * special value meaning "unbalanced", which is passed straight up.
     */
    static boolean isBalanced(Node root) {
        return heightOrUnbalanced(root) != UNBALANCED;
    }

    private static final int UNBALANCED = -2;

    private static int heightOrUnbalanced(Node n) {
        if (n == null) {
            return -1;
        }
        int left = heightOrUnbalanced(n.left());
        int right = heightOrUnbalanced(n.right());
        if (left == UNBALANCED || right == UNBALANCED || Math.abs(left - right) > 1) {
            return UNBALANCED;
        }
        return 1 + Math.max(left, right);
    }

    public static void main(String[] args) {
        Node tree = new Node('a', new Node('b', leaf('d'), null), leaf('c'));
        System.out.println("size " + size(tree) + ", height " + height(tree) + ", leaves " + leaves(tree)); // size 4, height 2, leaves 2
        Node stick = new Node('a', null, new Node('b', null, leaf('c')));
        System.out.println(isBalanced(tree) + " " + isBalanced(stick));     // true false
    }
}
