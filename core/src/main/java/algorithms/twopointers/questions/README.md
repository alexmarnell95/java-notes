# Two pointers and sliding window: practice questions

Up to 10 questions, from very easy ("just define it") to medium ("use it to do this"). Later questions may build on earlier answers.
- Model answers: [`answers/`](answers/), one class per question (`Q1.java`, `Q2.java`, ...). Facts worth memorising are listed under **Remember**.
- My attempts: [`attempts/`](attempts/), with matching names, written before looking at the answers
- Reference implementation: [`examples/`](../examples/)

| # | Topic | Difficulty | Builds on |
|---|---|---|---|
| 1 | Reverse an array in place | Very easy | |
| 2 | Palindrome check | Easy | Q1 |
| 3 | Pair with a target sum in a sorted array | Easy–medium | Q1 |
| 4 | Remove duplicates in place: slow and fast pointers | Easy–medium | |
| 5 | Merge two sorted arrays | Easy–medium | Q3 |
| 6 | Fixed-size sliding window: best k in a row | Medium | |
| 7 | Variable-size sliding window: longest substring without repeats | Medium | Q6 |

---

## Q1: Reverse an array in place
Reverse an `int[]` using two indexes, one at each end, moving towards each other. What are the time and extra space?

## Q2: Palindrome check
*Builds on Q1.*
Check whether a sentence is a palindrome, ignoring case and anything that isn't a letter or digit, e.g. `"A man, a plan, a canal: Panama"`. Don't build a cleaned copy of the string.

## Q3: Pair with a target sum in a sorted array
*Builds on Q1.*
Given a **sorted** array, find two numbers that add up to a target. First write the O(n²) version, then the O(n) two-pointer version. Why is it safe to move the left pointer when the sum is too small? How would you solve it if the array weren't sorted?

## Q4: Remove duplicates in place: slow and fast pointers
Remove duplicates from a **sorted** array in place. Return the new length, with the unique values at the front. Then use the same pattern to move all zeros to the end while keeping the other values in order.

## Q5: Merge two sorted arrays
*Builds on Q3.*
Merge two sorted arrays into one sorted array in O(n + m). Where have you seen this before?

## Q6: Fixed-size sliding window: best k in a row
Given daily prices, find the highest total over any 5 consecutive days in O(n), not O(n·k). Explain how the window "slides".

## Q7: Variable-size sliding window: longest substring without repeats
*Builds on Q6.*
Find the length of the longest substring with no repeated characters, e.g. `"abcabcbb"` gives 3 (`"abc"`). Grow the window on the right; shrink it from the left when a repeat appears.
