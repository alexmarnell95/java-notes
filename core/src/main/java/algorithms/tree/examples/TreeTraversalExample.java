package algorithms.tree.examples;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Queue;

/**
 * Visiting every node of a tree. All O(n).
 *
 *   PRE-ORDER    node, left, right    copying or printing a tree: parents come before children
 *   IN-ORDER     left, node, right    a BST's values in sorted order
 *   POST-ORDER   left, right, node    deleting, or adding up sizes: children come before parents
 *   LEVEL-ORDER  row by row           the nearest first. Uses a queue; the others use a stack (or recursion)
 */
public final class TreeTraversalExample {

    record Node(int value, Node left, Node right) {
        Node(int value) {
            this(value, null, null);
        }
    }

    static void preOrder(Node n, List<Integer> out) {
        if (n == null) {
            return;
        }
        out.add(n.value());                      // move this line to get the other two orders
        preOrder(n.left(), out);
        preOrder(n.right(), out);
    }

    static void postOrder(Node n, List<Integer> out) {
        if (n == null) {
            return;
        }
        postOrder(n.left(), out);
        postOrder(n.right(), out);
        out.add(n.value());
    }

    /** Recursive in-order is the same shape. This one uses its own stack, so a deep tree can't overflow the call stack. */
    static List<Integer> inOrderIterative(Node root) {
        List<Integer> out = new ArrayList<>();
        Deque<Node> stack = new ArrayDeque<>();
        Node current = root;
        while (current != null || !stack.isEmpty()) {
            while (current != null) {            // go as far left as possible
                stack.push(current);
                current = current.left();
            }
            current = stack.pop();
            out.add(current.value());
            current = current.right();
        }
        return out;
    }

    /** The queue holds exactly one level at the start of each round, so its size says how many to take. */
    static List<List<Integer>> levelOrder(Node root) {
        List<List<Integer>> levels = new ArrayList<>();
        Queue<Node> queue = new ArrayDeque<>();
        if (root != null) {
            queue.offer(root);                   // ArrayDeque doesn't allow null
        }
        while (!queue.isEmpty()) {
            List<Integer> level = new ArrayList<>();
            for (int left = queue.size(); left > 0; left--) {
                Node n = queue.poll();
                level.add(n.value());
                if (n.left() != null) {
                    queue.offer(n.left());
                }
                if (n.right() != null) {
                    queue.offer(n.right());
                }
            }
            levels.add(level);
        }
        return levels;
    }

    public static void main(String[] args) {
        Node root = new Node(4, new Node(2, new Node(1), new Node(3)), new Node(6, new Node(5), new Node(7)));
        List<Integer> pre = new ArrayList<>();
        preOrder(root, pre);
        System.out.println(pre);                      // [4, 2, 1, 3, 6, 5, 7]
        System.out.println(inOrderIterative(root));   // [1, 2, 3, 4, 5, 6, 7]
        List<Integer> post = new ArrayList<>();
        postOrder(root, post);
        System.out.println(post);                     // [1, 3, 2, 5, 7, 6, 4]
        System.out.println(levelOrder(root));         // [[4], [2, 6], [1, 3, 5, 7]]
    }
}
