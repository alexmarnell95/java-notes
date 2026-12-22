# Trees: practice questions

Up to 10 questions, from very easy ("just define it") to medium ("use it to do this"). Later questions may build on earlier answers.
- Model answers: [`answers/`](answers/), one class per question (`Q1.java`, `Q2.java`, ...). Facts worth memorising are listed under **Remember**.
- My attempts: [`attempts/`](attempts/), with matching names, written before looking at the answers
- In the test data, a line with no semicolon is something to print (or work out), and the comment after it is the result to expect.
- Reference implementation: [`examples/`](../examples/)

| # | Topic | Difficulty | Builds on |
|---|---|---|---|
| 1 | Tree vocabulary: size and height | Very easy | [recursion](../../recursion/notes/README.md) |
| 2 | Traversals: pre-order, in-order, post-order and level-order | Easy | Q1 |
| 3 | Binary search tree: insert and contains | Easy–medium | Q1 |
| 4 | BST queries: min, max, sorted order, k-th smallest | Medium | Q2, Q3 |
| 5 | BST delete | Medium | Q4 |
| 6 | Validate a BST | Medium | Q3 |
| 7 | Lowest common ancestor in a BST | Medium | Q3 |
| 8 | Balanced trees and `TreeMap` | Easy–medium | Q3 |

---

All the questions share Q1's `Node` class (`Q1.Node`).

## Q1: Tree vocabulary: size and height
Define root, leaf, parent, child, depth, height, binary tree and binary search tree (in comments). Then write:
```java
static final class Node {
    final int value;
    Node left, right;
    Node(int value)
    Node(int value, Node left, Node right)
}
static Node sampleTree()          // builds the tree below by hand, and returns its root
static int size(Node node)        // the number of nodes; recursive; 0 for null
static int height(Node node)      // the number of edges on the longest path down; recursive; -1 for null, 0 for a leaf
```
```
        8
      /   \
     3     10
    / \      \
   1   6      14
```
For this tree, `size` is 6 and `height` is 2.

**Test data:**
```java
size(sampleTree())       // 6
height(sampleTree())     // 2
size(null)               // 0
height(null)             // -1
height(new Node(5))      // 0
```

## Q2: Traversals: pre-order, in-order, post-order and level-order
*Builds on Q1.*
Write each traversal so that it adds the values to a list, rather than printing them:
```java
static void preOrder(Q1.Node node, List<Integer> out)       // recursive: node, left, right
static void inOrder(Q1.Node node, List<Integer> out)        // recursive: left, node, right
static void postOrder(Q1.Node node, List<Integer> out)      // recursive: left, right, node
static List<List<Integer>> levelOrder(Q1.Node root)         // with a queue: one list per level, e.g. [[8], [3, 10], [1, 6, 14]]
```
Print each for Q1's tree. Give one use for each order.

Expected:
```
pre-order   [8, 3, 1, 6, 10, 14]
in-order    [1, 3, 6, 8, 10, 14]
post-order  [1, 6, 3, 14, 10, 8]
level-order [[8], [3, 10], [1, 6, 14]]
```

## Q3: Binary search tree: insert and contains
*Builds on Q1.*
Write:
```java
static final class Bst {
    Q1.Node root;
    void insert(int value)                          // calls the recursive helper below; ignores duplicates
    private Q1.Node insert(Q1.Node node, int value) // returns the (possibly new) root of this subtree
    boolean contains(int value)                     // iterative: walk down from the root
}
```
What's the Big-O when the tree is balanced? Insert 1, 2, 3, ..., 1000 in order into a new tree and print its `Q1.height`: what happened?

**Test data:**
```java
Bst tree = new Bst();
for (int value : new int[] {8, 3, 10, 1, 6, 14}) {
    tree.insert(value);
}
tree.contains(6)         // true
tree.contains(7)         // false
Q1.height(tree.root)     // 2
tree.insert(6);          // a duplicate: ignored
Q1.size(tree.root)       // 6
```

## Q4: BST queries: min, max, sorted order, k-th smallest
*Builds on Q2 and Q3.*
Write, for a BST:
```java
static int min(Q1.Node root)                     // the leftmost node
static int max(Q1.Node root)                     // the rightmost node
static List<Integer> toSortedList(Q1.Node root)  // in-order
static int kthSmallest(Q1.Node root, int k)      // k = 1 is the smallest; stop as soon as it's found
```
You can assume the tree isn't empty, and that `k` is from 1 to its size.

Why does an in-order traversal of a BST come out sorted?

**Test data:**
```java
Q3.Bst tree = new Q3.Bst();
for (int value : new int[] {50, 30, 70, 20, 40, 60, 80}) {
    tree.insert(value);
}
min(tree.root)               // 20
max(tree.root)               // 80
toSortedList(tree.root)      // [20, 30, 40, 50, 60, 70, 80]
kthSmallest(tree.root, 1)    // 20
kthSmallest(tree.root, 3)    // 40
```

## Q5: BST delete
*Builds on Q4.*
Write:
```java
static Q1.Node delete(Q1.Node node, int value)    // returns the new root of this subtree; a missing value changes nothing
```
Handle all three cases: a leaf, a node with one child, and a node with two children (replace its value with the smallest value in its right subtree, then delete that value from the right subtree). On a BST built from `50, 30, 70, 20, 40, 60, 80`, delete 20 (a leaf), then 30 (now one child), then 50 (two children), printing the in-order list and the root after each.

Expected:

| Delete | In-order list | Root |
|---|---|---|
| 20 | `[30, 40, 50, 60, 70, 80]` | 50 |
| 30 | `[40, 50, 60, 70, 80]` | 50 |
| 50 | `[40, 60, 70, 80]` | 60 |

## Q6: Validate a BST
*Builds on Q3.*
Write:
```java
static boolean naiveCheck(Q1.Node node)       // each node > its left child and < its right child (not enough!)
static boolean isValidBst(Q1.Node node)       // calls the helper below with the widest possible range
private static boolean isValid(Q1.Node node, long min, long max)    // every node's value must be in (min, max)
```
Build a tree where `naiveCheck` passes but the tree is *not* a valid BST (root 10, left child 5 with a right child 12, right child 15), and show both results.

**Test data:**
```java
Q1.Node tricky = new Q1.Node(10,
        new Q1.Node(5, null, new Q1.Node(12)),
        new Q1.Node(15));
naiveCheck(tricky)              // true: wrong!
isValidBst(tricky)              // false
isValidBst(Q1.sampleTree())     // true
```

## Q7: Lowest common ancestor in a BST
*Builds on Q3.*
Write:
```java
static int lowestCommonAncestor(Q1.Node root, int a, int b)
// O(height), no extra memory; IllegalArgumentException("empty tree") for a null root
```
Use the ordering: if both values are smaller than the current node, go left; if both are bigger, go right; otherwise this node is the answer. You can assume both values are in the tree. A node counts as its own ancestor.

**Test data:**
```java
Q1.Node root = Q1.sampleTree();
lowestCommonAncestor(root, 1, 6)      // 3
lowestCommonAncestor(root, 1, 14)     // 8
lowestCommonAncestor(root, 10, 14)    // 10
lowestCommonAncestor(null, 1, 2)      // throws IllegalArgumentException
```

## Q8: Balanced trees and `TreeMap`
*Builds on Q3.*
What does "balanced" mean, and why does it matter? Write:
```java
static boolean isBalanced(Q1.Node root)
// at every node, the heights of the two subtrees differ by at most 1; O(n), using the helper below
private static int checkedHeight(Q1.Node node)    // the height, or a special value (e.g. Integer.MIN_VALUE) meaning "unbalanced below here"
```
Check Q1's tree (balanced) and a "stick" made by inserting 1 to 5 in order with Q3's `Bst` (not balanced). Name two self-balancing trees.

Then make a `TreeMap<Integer, String>` of ask prices to orders (`101=order-A`, `105=order-B`, `110=order-C`), and use `firstEntry` (the best ask), `floorKey(107)`, `ceilingKey(102)` and `headMap(106)` on it.

Expected from the `TreeMap`: `101=order-A`, `105`, `105` and `{101=order-A, 105=order-B}`.
