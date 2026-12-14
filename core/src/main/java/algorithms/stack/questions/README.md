# Stack: practice questions

Up to 10 questions, from very easy ("just define it") to medium ("use it to do this"). Later questions may build on earlier answers.
- Model answers: [`answers/`](answers/), one class per question (`Q1.java`, `Q2.java`, ...). Facts worth memorising are listed under **Remember**.
- My attempts: [`attempts/`](attempts/), with matching names, written before looking at the answers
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
What does LIFO mean? Name the core stack operations and their Big-O. Give three real uses of a stack. Why should you use `ArrayDeque` rather than `java.util.Stack`?

## Q2: An array-backed stack
*Builds on Q1.*
Implement a generic `ArrayStack<E>` with `push`, `pop`, `peek`, `isEmpty` and `size`. It should grow when full. Why should `pop` set the old slot to `null`?

## Q3: A linked stack
*Builds on Q1 and [linked list](../../linkedlist/notes/README.md).*
Implement the same stack with linked nodes, pushing and popping at the head. Compare it with Q2: when would you choose each?

## Q4: Balanced brackets
*Builds on Q2.*
Check whether a string's `()`, `[]` and `{}` are balanced and correctly nested. For example, `"{[()]}"` is balanced; `"([)]"` and `"(("` are not.

## Q5: Evaluate a postfix expression
*Builds on Q2.*
Evaluate reverse Polish notation such as `"3 4 + 2 *"` (= 14). Why does postfix need no brackets or precedence rules?

## Q6: A stack with O(1) `min()`
*Builds on Q2.*
Design a stack of ints that supports `push`, `pop` and `min()`, all in O(1).
