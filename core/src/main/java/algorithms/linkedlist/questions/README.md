# Linked list: practice questions

Up to 10 questions, from very easy ("just define it") to medium ("use it to do this"). Later questions may build on earlier answers.
- Model answers: [`answers/`](answers/), one class per question (`Q1.java`, `Q2.java`, ...). Facts worth memorising are listed under **Remember**.
- My attempts: [`attempts/`](attempts/), with matching names, written before looking at the answers
- In the test data, a line with no semicolon is something to print (or work out), and the comment after it is the result to expect.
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

**Test data:**
```java
MyIntList list = new MyIntList();
list.addLast(2);
list.addLast(3);
list.addFirst(1);
list             // [1, 2, 3]
list.get(2)      // 3
list.get(3)      // throws IndexOutOfBoundsException
```

## Q2: Removing elements
*Builds on Q1.*
Copy Q1's list (with `addLast` and `toString`) and add:
```java
int removeFirst()             // removes and returns the head's value; NoSuchElementException if empty
boolean remove(int value)     // removes the first node with that value; false if there isn't one
```
Test these cases: an empty list, removing the head, removing the tail, and removing the only element. After each, check that `head`, `tail` and `size` are still correct (e.g. that `addLast` still works).

**Test data:**
```java
// starting from [1, 2, 3, 4]
list.remove(1)        // true: the head. Now [2, 3, 4]
list.remove(4)        // true: the tail. Now [2, 3]
list.remove(99)       // false
list.removeFirst()    // 2
list.removeFirst()    // 3: the only element. Now []
list.removeFirst()    // throws NoSuchElementException
list.addLast(7);      // still works: now [7]
```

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

**Test data:**
```java
MyLinkedList<String> names = new MyLinkedList<>();
names.add("Alice");
names.add(null);
names.add("Bob");
names.size()          // 3
names.remove(null)    // true
names.remove("Zoe")   // false
names.size()          // 2: the loop now prints Alice, then Bob
```

## Q4: Reverse a list in place
*Builds on Q1.*
Using a bare node (`static final class Node { final int value; Node next; }`, with a constructor `Node(int value, Node next)`) rather than a list class, write:
```java
static Node reverse(Node head)             // iterative; returns the new head
static Node reverseRecursive(Node head)    // recursive; returns the new head
static String toString(Node head)          // e.g. "1 -> 2 -> 3"; "" for null
```
Re-point the `next` references: don't create new nodes. Test both methods:

**Test data:**
```java
Node list = new Node(1, new Node(2, new Node(3, new Node(4, new Node(5, null)))));
list = reverse(list);
Q4.toString(list)               // 5 -> 4 -> 3 -> 2 -> 1
list = reverseRecursive(list);
Q4.toString(list)               // 1 -> 2 -> 3 -> 4 -> 5
Q4.toString(reverse(new Node(1, null)))    // 1
reverse(null)                   // null
```

## Q5: Slow and fast pointers: middle node and cycle detection
*Builds on Q1.*
Write:
```java
static Node build(int count)           // a list 1 -> 2 -> ... -> count
static Node middle(Node head)          // in one pass, without knowing the size; for an even count, the second middle
static boolean hasCycle(Node head)     // O(1) extra memory
```
For `hasCycle`, use 6 nodes. Check it's `false`, then make a cycle by pointing the last node's `next` back to the third node.

It should then be `true`.

**Test data:**
```java
middle(build(5)).value    // 3
middle(build(6)).value    // 4
hasCycle(build(6))        // false
```

## Q6: Doubly linked list
*Builds on Q2.*
Build a doubly linked list with sentinel (dummy) head and tail nodes, which are never removed:
```java
static final class Node<E> { E value; Node<E> prev; Node<E> next; }
static final class DoublyLinkedList<E> {
    Node<E> addLast(E value)     // O(1); returns the new node, so the caller can remove it later
    void remove(Node<E> node)    // O(1): unlinks the node
    E removeLast()               // O(1); NoSuchElementException if empty
    public String toString()     // e.g. "[a <-> b <-> c]"
}
```
Why can't a singly linked list remove its last node in O(1)? Why do sentinels simplify the code?

**Test data:**
```java
DoublyLinkedList<String> list = new DoublyLinkedList<>();
list.addLast("a");
Node<String> b = list.addLast("b");
list.addLast("c");
list                 // [a <-> b <-> c]
list.remove(b);
list                 // [a <-> c]
list.removeLast()    // c
list.removeLast()    // a
list.removeLast()    // throws NoSuchElementException
```

## Q7: Merge two sorted lists
*Builds on Q1.*
Write:
```java
static Node merge(Node a, Node b)      // re-links the existing nodes into one sorted list; returns its head
static Node of(int... values)          // builds a list, for testing
static String toString(Node head)      // e.g. "1 -> 2 -> 3"
```
Use a dummy head node to avoid special cases. An empty list is `null`.

**Test data:**
```java
Q7.toString(merge(of(1, 3, 5), of(2, 4, 6, 8)))    // 1 -> 2 -> 3 -> 4 -> 5 -> 6 -> 8
Q7.toString(merge(null, of(5)))                    // 5
```
