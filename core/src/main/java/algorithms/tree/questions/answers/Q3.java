package algorithms.tree.questions.answers;

/**
 * Q3: Binary search tree: insert and contains.
 *
 * At each node, go LEFT if the value is smaller and RIGHT if it's bigger. That's binary search, but
 * following links. Insert walks down the same way and attaches a new leaf where it falls off the tree.
 *
 * Balanced (height about log n): insert and contains are O(log n). A million nodes is about 20 levels.
 * Inserting 1, 2, 3, ... in order: every node goes to the right, the tree becomes a LINKED LIST with
 * height n - 1, and every operation is O(n). That's why real trees balance themselves (Q8).
 *
 * Remember:
 * - BST operations are O(height): O(log n) if balanced, O(n) in the worst case.
 * - Sorted (or nearly sorted) input is the worst case for a plain BST.
 * - Decide how to handle duplicates: here they're ignored, like a Set.
 */
public final class Q3 {

    static final class Bst {
        Q1.Node root;

        void insert(int value) {
            root = insert(root, value);
        }

        private Q1.Node insert(Q1.Node node, int value) {
            if (node == null) {
                return new Q1.Node(value);                       // fell off the tree: put it here
            }
            if (value < node.value) {
                node.left = insert(node.left, value);
            } else if (value > node.value) {
                node.right = insert(node.right, value);
            }                                                    // equal: already present
            return node;
        }

        boolean contains(int value) {
            Q1.Node node = root;
            while (node != null) {
                if (value == node.value) {
                    return true;
                }
                node = value < node.value ? node.left : node.right;
            }
            return false;
        }
    }

    public static void main(String[] args) {
        Bst tree = new Bst();
        for (int v : new int[] {8, 3, 10, 1, 6, 14}) {
            tree.insert(v);
        }
        System.out.println(tree.contains(6) + " " + tree.contains(7));            // true false
        System.out.println("height " + Q1.height(tree.root));                     // 2

        Bst sorted = new Bst();
        for (int v = 1; v <= 1000; v++) {
            sorted.insert(v);
        }
        System.out.println("height after inserting 1..1000 in order: " + Q1.height(sorted.root)); // 999
    }
}
