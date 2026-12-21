# Linked list: practice questions

Up to 10 questions, from very easy ("just define it") to medium ("use it to do this"). Later questions may build on earlier answers.
- Model answers: [`answers/`](answers/), one class per question (`Q1.java`, `Q2.java`, ...). Facts worth memorising are listed under **Remember**.
- My attempts: [`attempts/`](attempts/), with matching names, written before looking at the answers
- Reference implementation: [`examples/`](../examples/)

| # | Topic | Difficulty | Builds on |
|---|---|---|---|
| 1 | Nodes, head and tail | Very easy | |
| 2 | Removing elements | Easy | Q1 |
| 3 | Generic and iterable | Easy–medium | Q2, [generics](../../../features/generics/notes/README.md) |
| 4 | Reverse a list in place | Medium | Q1 |
| 5 | Slow and fast pointers: middle node and cycle detection | Medium | Q1 |
| 6 | Doubly linked list | Medium | Q2 |
| 7 | Merge two sorted lists | Medium | Q1 |

---

Each question has its own small `Node` class, nested in that question's class.

## Q1: Nodes, head and tail
Build a singly linked list of `int`s:
```java
static final class Node {
    int value;
    Node next;
    Node(int value)
}
static final class MyIntList {
    private Node head;
    private Node tail;
    private int size;
    void addFirst(int value)
    void addLast(int value)
    int get(int index)          // IndexOutOfBoundsException if index < 0 or index >= size
    public String toString()    // e.g. "[1, 2, 3]"
}
```
Give the Big-O of each method, and compare them with `ArrayList`.

## Q2: Removing elements
*Builds on Q1.*
Copy Q1's list (with `addLast` and `toString`) and add:
```java
int removeFirst()             // removes and returns the head's value; NoSuchElementException if empty
boolean remove(int value)     // removes the first node with that value; false if there isn't one
```
Test these cases: an empty list, removing the head, removing the tail, and removing the only element. After each, check that `head`, `tail` and `size` are still correct (e.g. that `addLast` still works).

## Q3: Generic and iterable
*Builds on Q2 and [generics](../../../features/generics/notes/README.md).*
Make it generic and usable in a for-each loop:
```java
static final class MyLinkedList<E> implements Iterable<E> {
    private static final class Node<E> { E value; Node<E> next; }
    void add(E value)                  // at the end
    boolean remove(E value)            // compares with Objects.equals, so null elements work
    int size()
    @Override public Iterator<E> iterator()    // hasNext() and next(); next() throws NoSuchElementException at the end
}
```
Loop over a `MyLinkedList<String>` containing a `null`, then remove the `null`.

## Q4: Reverse a list in place
*Builds on Q1.*
Using a bare node (`static final class Node { final int value; Node next; }`) rather than a list class, write:
```java
static Node reverse(Node head)             // iterative; returns the new head
static Node reverseRecursive(Node head)    // recursive; returns the new head
static String toString(Node head)          // e.g. "1 -> 2 -> 3"
```
Re-point the `next` references: don't create new nodes. Test both with a list of 1 to 5, a single node and `null`.

## Q5: Slow and fast pointers: middle node and cycle detection
*Builds on Q1.*
Write:
```java
static Node build(int count)           // a list 1 -> 2 -> ... -> count
static Node middle(Node head)          // in one pass, without knowing the size; for an even count, the second middle
static boolean hasCycle(Node head)     // O(1) extra memory
```
Test `middle` with 5 and 6 nodes. For `hasCycle`, make a cycle by pointing the last node's `next` back to the third node.

## Q6: Doubly linked list
*Builds on Q2.*
Build a doubly linked list with sentinel (dummy) head and tail nodes, which are never removed:
```java
static final class Node<E> { E value; Node<E> prev; Node<E> next; }
static final class DoublyLinkedList<E> {
    Node<E> addLast(E value)     // O(1); returns the new node, so the caller can remove it later
    void remove(Node<E> node)    // O(1): unlinks the node
    E removeLast()               // O(1); NoSuchElementException if empty
    public String toString()
}
```
Add `a`, `b` and `c`, remove `b` using the node `addLast` returned, then `removeLast()`. Why can't a singly linked list remove its last node in O(1)? Why do sentinels simplify the code?

## Q7: Merge two sorted lists
*Builds on Q1.*
Write:
```java
static Node merge(Node a, Node b)      // re-links the existing nodes into one sorted list; returns its head
static Node of(int... values)          // builds a list, for testing
static String toString(Node head)
```
Use a dummy head node to avoid special cases. Merge `of(1, 3, 5)` with `of(2, 4, 6, 8)`, and test with one list empty (`null`).
