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
Write:
```java
static long factorial(int n)                          // n! for n >= 0 (0! = 1)
static long factorialTraced(int n, String indent)     // the same, but prints each call and return, indented by depth
```
Identify the base case and the recursive case. Call `factorialTraced(4, "")`: the output shows what happens on the call stack. What happens if you forget the base case?

## Q2: Recursion on arrays and strings
*Builds on Q1.*
Write recursive versions (no loops) of:
```java
static int sum(int[] values)                // calls a private helper: sum(int[] values, int index)
static String reverse(String s)             // reverse("abc") = "cba"
static boolean isPalindrome(String s)       // calls a private helper: isPalindrome(String s, int left, int right)
```
What's the Big-O of each, in time and in stack space?

## Q3: Fibonacci and repeated work
*Builds on Q1.*
Write:
```java
private static long calls;              // incremented on every call to fibNaive
static long fibNaive(int n)             // fib(0) = 0, fib(1) = 1, fib(n) = fib(n-1) + fib(n-2)
static long fibIterative(int n)         // the same results, with a loop and two variables
```
Print `fibNaive(30)` and how many calls it made, then `fibIterative(30)` and `fibIterative(90)`. Why is the naive version so slow? (Dynamic programming comes back to this.)

## Q4: Fast power: halving the problem
*Builds on Q1.*
Write two versions, counting multiplications in a static field:
```java
private static int multiplications;
static long power(long base, int exponent)        // O(log n): x^n = (x^(n/2))^2, times x again if n is odd
static long powerLoop(long base, int exponent)    // O(n): multiply base in a loop
```
Compute 3^20 both ways (and check they agree), printing the number of multiplications for each.

## Q5: Backtracking: all subsets
*Builds on Q2.*
Write:
```java
static List<List<Integer>> subsets(int[] values)
// calls a private helper: explore(int[] values, int index, List<Integer> current, List<List<Integer>> results)
```
At each index, choose to "take it" (add to `current`, explore, then remove it again) or "skip it". When `index` reaches the end, add a **copy** of `current` to the results. Print all subsets of `[1, 2, 3]`.

How many subsets does a set of n elements have? What are "choose, explore, un-choose"? Why must you add a copy of `current`, not `current` itself?

## Q6: Backtracking: all permutations
*Builds on Q5.*
Write:
```java
static List<String> permutations(String s)
// calls a private helper: build(char[] chars, boolean[] used, StringBuilder current, List<String> results)
```
Print all orderings of `"abc"`. Then change it so duplicates are skipped for input `"aab"` (3 results, not 6). Hint: sort the characters first, and skip a character that's the same as the previous one when the previous one isn't used. How many permutations does a string of n distinct characters have?
