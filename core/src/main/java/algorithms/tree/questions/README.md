# Trees: practice questions

Up to 10 questions, from very easy ("just define it") to medium ("use it to do this"). Later questions may build on earlier answers.
- Model answers: [`answers/`](answers/), one class per question (`Q1.java`, `Q2.java`, ...). Facts worth memorising are listed under **Remember**.
- My attempts: [`attempts/`](attempts/), with matching names, written before looking at the answers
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

## Q1: Tree vocabulary: size and height
Define root, leaf, parent, child, depth, height, binary tree and binary search tree. Build this tree by hand and write recursive `size` and `height`:
```
        8
      /   \
     3     10
    / \      \
   1   6      14
```

## Q2: Traversals: pre-order, in-order, post-order and level-order
*Builds on Q1.*
Print Q1's tree in pre-order, in-order and post-order (recursively), and in level order (using a queue). Give one use for each order.

## Q3: Binary search tree: insert and contains
*Builds on Q1.*
Implement a BST of `int`s with `insert` and `contains`. What's the Big-O when the tree is balanced? What happens if you insert 1, 2, 3, ..., 1000 in order?

## Q4: BST queries: min, max, sorted order, k-th smallest
*Builds on Q2 and Q3.*
Add `min()`, `max()`, `toSortedList()` and `kthSmallest(k)`. Why does an in-order traversal of a BST come out sorted?

## Q5: BST delete
*Builds on Q4.*
Implement `delete(value)`, handling all three cases: a leaf, a node with one child, and a node with two children.

## Q6: Validate a BST
*Builds on Q3.*
Write `isValidBst(node)`. Show a tree where "each node is bigger than its left child and smaller than its right child" passes, but the tree is *not* a valid BST.

## Q7: Lowest common ancestor in a BST
*Builds on Q3.*
Find the lowest common ancestor of two values in a BST in O(height), using the ordering, with no extra memory.

## Q8: Balanced trees and `TreeMap`
*Builds on Q3.*
What does "balanced" mean, and why does it matter? Write `isBalanced(node)`. Name two self-balancing trees. Then use `TreeMap` for `floorKey`, `ceilingKey`, `headMap` and `firstEntry`, with prices as keys.
