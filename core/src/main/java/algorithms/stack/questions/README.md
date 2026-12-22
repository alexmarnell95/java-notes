# Stack: practice questions

Up to 10 questions, from very easy ("just define it") to medium ("use it to do this"). Later questions may build on earlier answers.
- Model answers: [`answers/`](answers/), one class per question (`Q1.java`, `Q2.java`, ...). Facts worth memorising are listed under **Remember**.
- My attempts: [`attempts/`](attempts/), with matching names, written before looking at the answers
- In the test data, a line with no semicolon is something to print (or work out), and the comment after it is the result to expect.
- Reference implementation: [`examples/`](../examples/)

| # | Topic | Difficulty | Builds on |
|---|---|---|---|
| 1 | LIFO and the JDK's stacks | Very easy | |
| 2 | An array-backed stack | Easy | Q1 |
| 3 | A linked stack | Easy | Q1, [linked list](../../linkedlist/notes/README.md) |
| 4 | Balanced brackets | Easy–medium | Q2 |
| 5 | Evaluate a postfix expression | Medium | Q2 |
| 6 | A stack with O(1) `min()` | Medium | Q2 |

---

## Q1: LIFO and the JDK's stacks
What does LIFO mean? Name the core stack operations and their Big-O. Give three real uses of a stack. Why should you use `ArrayDeque` rather than `java.util.Stack`? Answer in comments.

In `main`, push `"first"`, `"second"` and `"third"` onto a `Deque<String> stack = new ArrayDeque<>()`, then `peek` once and `pop` twice, printing each: `third`, `third`, `second`.

## Q2: An array-backed stack
*Builds on Q1.*
Write:
```java
static final class ArrayStack<E> {
    private E[] elements;      // starts small (e.g. 2) and doubles when full
    private int size;
    ArrayStack()
    void push(E value)
    E pop()                    // NoSuchElementException("stack is empty") if empty
    E peek()                   // NoSuchElementException if empty
    boolean isEmpty()
    int size()
}
```
You can't write `new E[n]`: use `(E[]) new Object[n]` with `@SuppressWarnings("unchecked")`. Push 1 to 5 (forcing it to grow), then pop them all. Why should `pop` set the old slot to `null`?

Expected: `peek()` gives 5 and `size()` gives 5, then the pops give `5 4 3 2 1`. One more `pop()` throws.

## Q3: A linked stack
*Builds on Q1 and [linked list](../../linkedlist/notes/README.md).*
Implement the same stack with linked nodes, pushing and popping at the head:
```java
static final class LinkedStack<E> {
    private record Node<E>(E value, Node<E> next) { }
    private Node<E> top;
    private int size;
    void push(E value)
    E pop()                    // NoSuchElementException if empty (peek too)
    E peek()
    boolean isEmpty()
}
```
Compare it with Q2: when would you choose each?

**Test data:**
```java
LinkedStack<String> undo = new LinkedStack<>();
undo.push("type hello");
undo.push("make bold");
undo.push("delete word");
undo.pop()         // delete word
undo.pop()         // make bold
undo.peek()        // type hello
undo.isEmpty()     // false
undo.pop()         // type hello
undo.pop()         // throws NoSuchElementException
```

## Q4: Balanced brackets
*Builds on Q2.*
Write:
```java
static boolean isBalanced(String s)    // ignores characters other than brackets
```
using a stack (`ArrayDeque<Character>` is fine). `"{[()]}"` and `"a(b)c"` are balanced; `"([)]"`, `"(("` and `")("` are not. A `Map<Character, Character>` from each closing bracket to its opening partner keeps the code short.

**Test data:**
```java
isBalanced("{[()]}")    // true
isBalanced("a(b)c")     // true
isBalanced("")          // true
isBalanced("([)]")      // false: closed in the wrong order
isBalanced("((")        // false: never closed
isBalanced(")(")        // false: nothing to close
```

## Q5: Evaluate a postfix expression
*Builds on Q2.*
Write:
```java
static long evaluate(String postfix)
// tokens separated by spaces; supports + - * /; IllegalArgumentException("malformed expression: ...")
// if there aren't enough operands, or more than one value is left at the end
```
`"3 4 + 2 *"` = 14, and `"5 1 2 + 4 * + 3 -"` = 14. Why does postfix need no brackets or precedence rules?

**Test data:**
```java
evaluate("3 4 + 2 *")            // 14
evaluate("10 2 -")               // 8: the order matters for - and /
evaluate("20 4 /")               // 5
evaluate("5 1 2 + 4 * + 3 -")    // 14
evaluate("3 +")                  // throws IllegalArgumentException
evaluate("3 4")                  // throws IllegalArgumentException
```

## Q6: A stack with O(1) `min()`
*Builds on Q2.*
Design:
```java
static final class MinStack {
    void push(int value)
    int pop()
    int min()      // the smallest value currently in the stack
}
```
All three must be O(1), so `min()` can't search the stack. Hint: keep a second stack. You can assume `pop` and `min` are never called on an empty stack.

**Test data:**
```java
MinStack stack = new MinStack();
stack.push(5);
stack.min()    // 5
stack.push(2);
stack.min()    // 2
stack.push(8);
stack.min()    // 2
stack.push(1);
stack.min()    // 1
stack.pop()    // 1
stack.min()    // 2
```
