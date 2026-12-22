# Two pointers and sliding window: practice questions

Up to 10 questions, from very easy ("just define it") to medium ("use it to do this"). Later questions may build on earlier answers.
- Model answers: [`answers/`](answers/), one class per question (`Q1.java`, `Q2.java`, ...). Facts worth memorising are listed under **Remember**.
- My attempts: [`attempts/`](attempts/), with matching names, written before looking at the answers
- In the test data, a line with no semicolon is something to print (or work out), and the comment after it is the result to expect.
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
What are the time and extra space?

**Test data:**
```java
int[] odd = {1, 2, 3, 4, 5};
int[] even = {1, 2, 3, 4};
reverse(odd);
reverse(even);
odd     // [5, 4, 3, 2, 1]
even    // [4, 3, 2, 1]
```

## Q2: Palindrome check
*Builds on Q1.*
Write:
```java
static boolean isPalindrome(String s)    // ignores case, and anything that isn't a letter or digit
```
`"A man, a plan, a canal: Panama"` is a palindrome; `"race a car"` isn't. Don't build a cleaned copy of the string: skip the characters you don't want as you move the two indexes (`Character.isLetterOrDigit` helps).

**Test data:**
```java
isPalindrome("A man, a plan, a canal: Panama")    // true
isPalindrome("race a car")                        // false
isPalindrome(".,!")                               // true: nothing left to compare
```

## Q3: Pair with a target sum in a sorted array
*Builds on Q1.*
Find two numbers that add up to a target, returning their **indexes** as `new int[] {i, j}`, or an empty array (`new int[0]`) if there's no such pair:
```java
static int[] pairSlow(int[] sorted, int target)           // O(n²): try every pair
static int[] pairTwoPointers(int[] sorted, int target)    // O(n): one index at each end
static int[] pairUnsorted(int[] values, int target)       // O(n) for an unsorted array, using a HashMap of value -> index
```
Why is it safe to move the left pointer when the sum is too small?

**Test data:**
```java
int[] sorted = {1, 3, 4, 6, 8, 11};
pairSlow(sorted, 10)                          // [2, 3]: 4 + 6
pairTwoPointers(sorted, 10)                   // [2, 3]
pairTwoPointers(sorted, 100)                  // []
pairUnsorted(new int[] {8, 1, 6, 4}, 10)      // [2, 3]: 6 + 4
```

## Q4: Remove duplicates in place: slow and fast pointers
Write:
```java
static int removeDuplicates(int[] sorted)    // returns the new length; the unique values are moved to the front
static void moveZerosToEnd(int[] a)          // keeps the other values in their original order
```
`{1, 1, 2, 3, 3, 3, 4}` gives length 4, with `[1, 2, 3, 4]` at the front. `{0, 1, 0, 3, 12}` becomes `[1, 3, 12, 0, 0]`. Use a "slow" index for where the next kept value goes and a "fast" index that reads every value.

**Test data:**
```java
int[] a = {1, 1, 2, 3, 3, 3, 4};
int length = removeDuplicates(a);
length                       // 4
Arrays.copyOf(a, length)     // [1, 2, 3, 4]
int[] z = {0, 1, 0, 3, 12};
moveZerosToEnd(z);
z                            // [1, 3, 12, 0, 0]
```

## Q5: Merge two sorted arrays
*Builds on Q3.*
Write:
```java
static int[] merge(int[] a, int[] b)    // a new sorted array holding every element of both; O(n + m)
```
Where have you seen this before?

**Test data:**
```java
merge(new int[] {1, 4, 7, 10}, new int[] {2, 3, 8})    // [1, 2, 3, 4, 7, 8, 10]
merge(new int[] {}, new int[] {5})                     // [5]
```

## Q6: Fixed-size sliding window: best k in a row
Write:
```java
static int bestWindow(int[] values, int k)    // the highest total of any k consecutive values, in O(n); assume 1 <= k <= values.length
```
For the daily prices `{3, 1, 4, 1, 5, 9, 2, 6, 5, 3}` and k = 5, the answer is 27 (5 + 9 + 2 + 6 + 5). Explain how the window "slides" instead of re-adding k values each time.

**Test data:**
```java
int[] prices = {3, 1, 4, 1, 5, 9, 2, 6, 5, 3};
bestWindow(prices, 5)    // 27
bestWindow(prices, 1)    // 9
```

## Q7: Variable-size sliding window: longest substring without repeats
*Builds on Q6.*
Write:
```java
static String longestWithoutRepeats(String s)    // the longest substring with no repeated characters; the first one if there's a tie
```
e.g. `"abcabcbb"` gives `"abc"`, `"bbbbb"` gives `"b"` and `"pwwkew"` gives `"wke"`. Grow the window on the right; shrink it from the left when a repeat appears. A `Map<Character, Integer>` of each character's last index (or a `Set` of the characters in the window) helps.

**Test data:**
```java
longestWithoutRepeats("abcabcbb")    // abc
longestWithoutRepeats("bbbbb")       // b
longestWithoutRepeats("pwwkew")      // wke
longestWithoutRepeats("abba")        // ab: a tricky one, as the start must never move backwards
longestWithoutRepeats("").length()   // 0
```
