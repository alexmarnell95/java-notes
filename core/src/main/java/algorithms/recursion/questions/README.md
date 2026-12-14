# Recursion: practice questions

Up to 10 questions, from very easy ("just define it") to medium ("use it to do this"). Later questions may build on earlier answers.
- Model answers: [`answers/`](answers/), one class per question (`Q1.java`, `Q2.java`, ...). Facts worth memorising are listed under **Remember**.
- My attempts: [`attempts/`](attempts/), with matching names, written before looking at the answers
- Reference implementation: [`examples/`](../examples/)

| # | Topic | Difficulty | Builds on |
|---|---|---|---|
| 1 | Base case and recursive case: factorial | Very easy | |
| 2 | Recursion on arrays and strings | Easy | Q1 |
| 3 | Fibonacci and repeated work | Easy–medium | Q1 |
| 4 | Fast power: halving the problem | Medium | Q1 |
| 5 | Backtracking: all subsets | Medium | Q2 |
| 6 | Backtracking: all permutations | Medium | Q5 |

---

## Q1: Base case and recursive case: factorial
Write a recursive `factorial(int n)`. Identify the base case and the recursive case. What happens on the call stack for `factorial(4)`? What happens if you forget the base case?

## Q2: Recursion on arrays and strings
*Builds on Q1.*
Write recursive versions of:
- `sum(int[] values)`, using a helper with an index
- `reverse(String s)`
- `isPalindrome(String s)`

What's the Big-O of each, in time and in stack space?

## Q3: Fibonacci and repeated work
*Builds on Q1.*
Write the naive recursive `fib(n)`. Count how many calls `fib(30)` makes. Why is it so slow? Fix it with an iterative version. (Dynamic programming comes back to this.)

## Q4: Fast power: halving the problem
*Builds on Q1.*
Write `power(long base, int exponent)` in O(log n) multiplications, using x^n = (x^(n/2))^2. Compare the number of multiplications with the simple O(n) loop.

## Q5: Backtracking: all subsets
*Builds on Q2.*
Print all subsets of `[1, 2, 3]` by choosing, at each element, to "take it" or "skip it". How many subsets does a set of n elements have? What are "choose, explore, un-choose"?

## Q6: Backtracking: all permutations
*Builds on Q5.*
Print all orderings of `"abc"`. Then change it so duplicates are skipped for input `"aab"`. How many permutations does a string of n distinct characters have?
