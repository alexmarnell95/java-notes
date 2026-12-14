package algorithms.tree.examples;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Queue;

/**
 * Tree traversals: recursive depth-first (pre/in/post), iterative in-order with a stack, and level-order with a queue.
 */
public final class TreeTraversalExample {

    record Node(int value, Node left, Node right) {
        Node(int value) {
            this(value, null, null);
        }
    }

    static void preOrder(Node n) {
        if (n == null) {
            return;
        }
        System.out.print(n.value() + " ");
        preOrder(n.left());
        preOrder(n.right());
    }

    static void inOrderIterative(Node root) {
        Deque<Node> stack = new ArrayDeque<>();
        Node current = root;
        while (current != null || !stack.isEmpty()) {
            while (current != null) {            // go as far left as possible
                stack.push(current);
                current = current.left();
            }
            current = stack.pop();
            System.out.print(current.value() + " ");
            current = current.right();
        }
    }

    static void levelOrder(Node root) {
        Queue<Node> queue = new ArrayDeque<>();
        queue.offer(root);
        while (!queue.isEmpty()) {
            Node n = queue.poll();
            System.out.print(n.value() + " ");
            if (n.left() != null) {
                queue.offer(n.left());
            }
            if (n.right() != null) {
                queue.offer(n.right());
            }
        }
    }

    public static void main(String[] args) {
        Node root = new Node(4, new Node(2, new Node(1), new Node(3)), new Node(6, new Node(5), new Node(7)));
        System.out.print("pre-order:   ");
        preOrder(root);                          // 4 2 1 3 6 5 7
        System.out.print("\nin-order:    ");
        inOrderIterative(root);                  // 1 2 3 4 5 6 7
        System.out.print("\nlevel-order: ");
        levelOrder(root);                        // 4 2 6 1 3 5 7
        System.out.println();
    }
}
