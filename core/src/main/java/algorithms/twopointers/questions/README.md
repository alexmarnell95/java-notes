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
Write:
```java
static void reverse(int[] a)    // reverses a in place, using two indexes moving towards each other
```
Test it with an even-length and an odd-length array. What are the time and extra space?

## Q2: Palindrome check
*Builds on Q1.*
Write:
```java
static boolean isPalindrome(String s)    // ignores case, and anything that isn't a letter or digit
```
`"A man, a plan, a canal: Panama"` is a palindrome; `"race a car"` isn't. Don't build a cleaned copy of the string: skip the characters you don't want as you move the two indexes (`Character.isLetterOrDigit` helps).

## Q3: Pair with a target sum in a sorted array
*Builds on Q1.*
Find two numbers that add up to a target, returning their **indexes** as `new int[] {i, j}`, or an empty array (`new int[0]`) if there's no such pair:
```java
static int[] pairSlow(int[] sorted, int target)           // O(n²): try every pair
static int[] pairTwoPointers(int[] sorted, int target)    // O(n): one index at each end
static int[] pairUnsorted(int[] values, int target)       // O(n) for an unsorted array, using a HashMap of value -> index
```
Why is it safe to move the left pointer when the sum is too small?

## Q4: Remove duplicates in place: slow and fast pointers
Write:
```java
static int removeDuplicates(int[] sorted)    // returns the new length; the unique values are moved to the front
static void moveZerosToEnd(int[] a)          // keeps the other values in their original order
```
`{1, 1, 2, 3, 3, 3, 4}` gives length 4, with `[1, 2, 3, 4]` at the front. `{0, 1, 0, 3, 12}` becomes `[1, 3, 12, 0, 0]`. Use a "slow" index for where the next kept value goes and a "fast" index that reads every value.

## Q5: Merge two sorted arrays
*Builds on Q3.*
Write:
```java
static int[] merge(int[] a, int[] b)    // a new sorted array holding every element of both; O(n + m)
```
Test it with arrays of different lengths, and with one empty. Where have you seen this before?

## Q6: Fixed-size sliding window: best k in a row
Write:
```java
static int bestWindow(int[] values, int k)    // the highest total of any k consecutive values, in O(n)
```
For the daily prices `{3, 1, 4, 1, 5, 9, 2, 6, 5, 3}` and k = 5, the answer is 27 (5 + 9 + 2 + 6 + 5). Explain how the window "slides" instead of re-adding k values each time.

## Q7: Variable-size sliding window: longest substring without repeats
*Builds on Q6.*
Write:
```java
static String longestWithoutRepeats(String s)    // the longest substring with no repeated characters
```
e.g. `"abcabcbb"` gives `"abc"`, `"bbbbb"` gives `"b"` and `"pwwkew"` gives `"wke"`. Grow the window on the right; shrink it from the left when a repeat appears. A `Map<Character, Integer>` of each character's last index (or a `Set` of the characters in the window) helps.
