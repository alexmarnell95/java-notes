package algorithms.tree.examples;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * A generic (unbalanced) binary search tree: insert, contains, delete, in-order traversal.
 * O(height) per operation: O(log n) if balanced, O(n) if the input was sorted.
 */
public final class BinarySearchTree<K extends Comparable<K>> {

    private static final class Node<K> {
        K key;
        Node<K> left;
        Node<K> right;

        Node(K key) {
            this.key = key;
        }
    }

    private Node<K> root;
    private int size;

    public void insert(K key) {
        root = insert(root, key);
    }

    private Node<K> insert(Node<K> node, K key) {
        if (node == null) {
            size++;
            return new Node<>(key);
        }
        int cmp = key.compareTo(node.key);
        if (cmp < 0) {
            node.left = insert(node.left, key);
        } else if (cmp > 0) {
            node.right = insert(node.right, key);
        }
        return node;
    }

    public boolean contains(K key) {
        Node<K> node = root;
        while (node != null) {
            int cmp = key.compareTo(node.key);
            if (cmp == 0) {
                return true;
            }
            node = cmp < 0 ? node.left : node.right;
        }
        return false;
    }

    public void delete(K key) {
        root = delete(root, key);
    }

    private Node<K> delete(Node<K> node, K key) {
        if (node == null) {
            return null;
        }
        int cmp = key.compareTo(node.key);
        if (cmp < 0) {
            node.left = delete(node.left, key);
        } else if (cmp > 0) {
            node.right = delete(node.right, key);
        } else {
            if (node.left == null || node.right == null) {
                size--;
                return node.left != null ? node.left : node.right;   // 0 or 1 child
            }
            Node<K> successor = node.right;                          // 2 children
            while (successor.left != null) {
                successor = successor.left;
            }
            node.key = successor.key;
            node.right = delete(node.right, successor.key);
        }
        return node;
    }

    public void inOrder(Consumer<K> visitor) {
        inOrder(root, visitor);
    }

    private void inOrder(Node<K> node, Consumer<K> visitor) {
        if (node != null) {
            inOrder(node.left, visitor);
            visitor.accept(node.key);
            inOrder(node.right, visitor);
        }
    }

    public int size() {
        return size;
    }

    public static void main(String[] args) {
        BinarySearchTree<String> tree = new BinarySearchTree<>();
        for (String s : new String[] {"m", "c", "x", "a", "e", "z"}) {
            tree.insert(s);
        }
        tree.delete("c");
        List<String> sorted = new ArrayList<>();
        tree.inOrder(sorted::add);
        System.out.println(sorted + " size " + tree.size());       // [a, e, m, x, z] size 5
        System.out.println(tree.contains("e") + " " + tree.contains("c")); // true false
    }
}
