package algorithms.tree.questions.answers;

import java.util.ArrayList;
import java.util.List;

/**
 * Q4: BST queries: min, max, sorted order, k-th smallest.
 *
 * min: keep going LEFT. max: keep going RIGHT. Both O(height).
 * In-order is sorted because it visits the left subtree (all smaller), then the node, then the right
 * subtree (all bigger), and that's true at every level.
 * k-th smallest: an in-order traversal that stops after k nodes. O(height + k). (Storing the subtree
 * size in each node gives O(height).)
 *
 * Remember:
 * - Min/max: go all the way left/right.
 * - In-order of a BST = sorted output. That's how TreeMap iterates its keys in order.
 */
public final class Q4 {

    static int min(Q1.Node root) {
        Q1.Node node = root;
        while (node.left != null) {
            node = node.left;
        }
        return node.value;
    }

    static int max(Q1.Node root) {
        Q1.Node node = root;
        while (node.right != null) {
            node = node.right;
        }
        return node.value;
    }

    static List<Integer> toSortedList(Q1.Node root) {
        List<Integer> out = new ArrayList<>();
        Q2.inOrder(root, out);
        return out;
    }

    private static int remaining;
    private static int answer;

    static int kthSmallest(Q1.Node root, int k) {
        remaining = k;
        answer = -1;
        walk(root);
        return answer;
    }

    private static void walk(Q1.Node node) {
        if (node == null || remaining == 0) {
            return;
        }
        walk(node.left);
        if (remaining > 0 && --remaining == 0) {
            answer = node.value;                  // the k-th node visited in order
            return;
        }
        walk(node.right);
    }

    public static void main(String[] args) {
        Q3.Bst tree = new Q3.Bst();
        for (int v : new int[] {50, 30, 70, 20, 40, 60, 80}) {
            tree.insert(v);
        }
        System.out.println("min " + min(tree.root) + ", max " + max(tree.root));  // min 20, max 80
        System.out.println("sorted " + toSortedList(tree.root));                  // [20, 30, 40, 50, 60, 70, 80]
        System.out.println("3rd smallest " + kthSmallest(tree.root, 3));          // 40
    }
}
