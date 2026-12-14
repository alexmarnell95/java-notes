# Dynamic programming: practice questions

Up to 10 questions, from very easy ("just define it") to medium ("use it to do this"). Later questions may build on earlier answers.
- Model answers: [`answers/`](answers/), one class per question (`Q1.java`, `Q2.java`, ...). Facts worth memorising are listed under **Remember**.
- My attempts: [`attempts/`](attempts/), with matching names, written before looking at the answers
- Reference implementation: [`examples/`](../examples/)

| # | Topic | Difficulty | Builds on |
|---|---|---|---|
| 1 | What dynamic programming is: memoised Fibonacci | Easy | [recursion Q3](../../recursion/questions/README.md) |
| 2 | Bottom-up tabulation: climbing stairs | Easy | Q1 |
| 3 | Coin change, and why greedy fails | Medium | Q2 |
| 4 | Grid paths with obstacles | Medium | Q2 |
| 5 | Longest common subsequence | Medium | Q4 |
| 6 | 0/1 knapsack | Medium | Q4 |
| 7 | Edit distance | Medium | Q5 |

---

## Q1: What dynamic programming is: memoised Fibonacci
What are *overlapping subproblems* and *optimal substructure*? Add a memo (cache) to the naive recursive Fibonacci from recursion Q3, and compare the number of calls. What's the difference between memoisation (top-down) and tabulation (bottom-up)?

## Q2: Bottom-up tabulation: climbing stairs
*Builds on Q1.*
You can climb 1 or 2 steps at a time. In how many ways can you climb `n` stairs? Write the recurrence, fill a table bottom-up, then reduce it to O(1) space.

## Q3: Coin change, and why greedy fails
*Builds on Q2.*
Find the fewest coins that make an amount, e.g. coins `{1, 3, 4}` and amount `6`. Show that "always take the biggest coin" gives the wrong answer here. Also return which coins were used.

## Q4: Grid paths with obstacles
*Builds on Q2.*
A robot starts at the top-left of a grid and can only move right or down. Count the paths to the bottom-right, avoiding blocked cells.

## Q5: Longest common subsequence
*Builds on Q4.*
Find the longest common subsequence of `"ABCBDAB"` and `"BDCABA"`, both its length and the subsequence itself. How is a subsequence different from a substring? Where is LCS used?

## Q6: 0/1 knapsack
*Builds on Q4.*
Given items with weights and values and a bag that holds weight `W`, maximise the total value. Each item can be taken at most once. Print the chosen items.

## Q7: Edit distance
*Builds on Q5.*
Compute the minimum number of single-character inserts, deletes and replacements that turn `"kitten"` into `"sitting"` (the Levenshtein distance). Use it to suggest the closest word from a small dictionary for a typo.
