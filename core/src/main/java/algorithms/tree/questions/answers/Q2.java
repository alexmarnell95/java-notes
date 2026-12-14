package algorithms.tree.questions.answers;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;

/**
 * Q2: Traversals: pre-order, in-order, post-order and level-order.
 *
 * The name says WHEN the node itself is visited, relative to its subtrees:
 *   PRE-order   node, left, right   8 3 1 6 10 14   copying or serialising a tree (the parent comes first)
 *   IN-order    left, node, right   1 3 6 8 10 14   a BST in SORTED order (Q4)
 *   POST-order  left, right, node   1 6 3 14 10 8   deleting or freeing a tree, or computing sizes
 *                                                   (the children are done first)
 *   LEVEL-order one level at a time 8 3 10 1 6 14   shortest paths, printing by level. Uses a QUEUE (BFS).
 *
 * Remember:
 * - Pre/in/post-order are depth-first (recursion, or an explicit stack). Level-order is breadth-first (a queue).
 * - In-order of a BST = sorted.
 */
public final class Q2 {

    static void preOrder(Q1.Node node, List<Integer> out) {
        if (node == null) {
            return;
        }
        out.add(node.value);
        preOrder(node.left, out);
        preOrder(node.right, out);
    }

    static void inOrder(Q1.Node node, List<Integer> out) {
        if (node == null) {
            return;
        }
        inOrder(node.left, out);
        out.add(node.value);
        inOrder(node.right, out);
    }

    static void postOrder(Q1.Node node, List<Integer> out) {
        if (node == null) {
            return;
        }
        postOrder(node.left, out);
        postOrder(node.right, out);
        out.add(node.value);
    }

    static List<List<Integer>> levelOrder(Q1.Node root) {
        List<List<Integer>> levels = new ArrayList<>();
        Queue<Q1.Node> queue = new ArrayDeque<>();
        if (root != null) {
            queue.offer(root);
        }
        while (!queue.isEmpty()) {
            int levelSize = queue.size();             // everything queued now is on the same level
            List<Integer> level = new ArrayList<>();
            for (int i = 0; i < levelSize; i++) {
                Q1.Node node = queue.poll();
                level.add(node.value);
                if (node.left != null) {
                    queue.offer(node.left);
                }
                if (node.right != null) {
                    queue.offer(node.right);
                }
            }
            levels.add(level);
        }
        return levels;
    }

    public static void main(String[] args) {
        Q1.Node root = Q1.sampleTree();
        List<Integer> pre = new ArrayList<>();
        List<Integer> in = new ArrayList<>();
        List<Integer> post = new ArrayList<>();
        preOrder(root, pre);
        inOrder(root, in);
        postOrder(root, post);
        System.out.println("pre-order   " + pre);               // [8, 3, 1, 6, 10, 14]
        System.out.println("in-order    " + in);                // [1, 3, 6, 8, 10, 14]
        System.out.println("post-order  " + post);              // [1, 6, 3, 14, 10, 8]
        System.out.println("level-order " + levelOrder(root));  // [[8], [3, 10], [1, 6, 14]]
    }
}
