# Searching: practice questions

Up to 10 questions, from very easy ("just define it") to medium ("use it to do this"). Later questions may build on earlier answers.
- Model answers: [`answers/`](answers/), one class per question (`Q1.java`, `Q2.java`, ...). Facts worth memorising are listed under **Remember**.
- My attempts: [`attempts/`](attempts/), with matching names, written before looking at the answers
- In the test data, a line with no semicolon is something to print (or work out), and the comment after it is the result to expect.
- Reference implementation: [`examples/`](../examples/)

| # | Topic | Difficulty | Builds on |
|---|---|---|---|
| 1 | Linear search | Very easy | |
| 2 | Binary search | Easy | Q1 |
| 3 | First and last occurrence | Easy–medium | Q2 |
| 4 | Insertion point, like `Arrays.binarySearch` | Medium | Q2 |
| 5 | Binary search on the answer: integer square root | Medium | Q2 |
| 6 | Search in a rotated sorted array | Medium | Q2 |

---

## Q1: Linear search
Write:
```java
static int indexOf(int[] values, int target)    // the index of the first match, or -1
```
What's its Big-O in the best, worst and average cases? When is linear search the right choice?

**Test data:**
```java
int[] values = {7, 3, 9, 3, 1};
indexOf(values, 3)     // 1: the first match
indexOf(values, 1)     // 4
indexOf(values, 42)    // -1
```

## Q2: Binary search
*Builds on Q1.*
Write an iterative (loop, not recursive) binary search:
```java
static int binarySearch(int[] sorted, int target)    // the index of target, or -1 if it isn't there
```
What must be true of the input? What's its Big-O? Why is `mid = low + (high - low) / 2` safer than `(low + high) / 2`? How many steps does it take at most for 1,000,000 elements?

**Test data:**
```java
int[] sorted = {1, 3, 5, 7, 9, 11};
binarySearch(sorted, 7)        // 3
binarySearch(sorted, 1)        // 0: the first element
binarySearch(sorted, 11)       // 5: the last element
binarySearch(sorted, 4)        // -1
binarySearch(new int[0], 4)    // -1: an empty array
```

## Q3: First and last occurrence
*Builds on Q2.*
In a sorted array with duplicates, e.g. `[1, 2, 2, 2, 3, 5]`, find the first and last index of a value, still in O(log n):
```java
static int first(int[] sorted, int target)    // first index of target, or -1
static int last(int[] sorted, int target)     // last index of target, or -1
static int count(int[] sorted, int target)    // how many times it appears (0 if missing), using first and last
```
Hint: when you find the target, don't stop. Remember the index and keep searching to the left (for `first`) or right (for `last`).

**Test data:**
```java
int[] sorted = {1, 2, 2, 2, 3, 5};
first(sorted, 2)    // 1
last(sorted, 2)     // 3
count(sorted, 2)    // 3
first(sorted, 4)    // -1
count(sorted, 4)    // 0
```

## Q4: Insertion point, like `Arrays.binarySearch`
*Builds on Q2.*
Change your binary search to work on a list, and to say where a missing value would go:
```java
static int binarySearch(List<Integer> sorted, int target)
// the index if found; otherwise -(insertionPoint) - 1, just like Arrays.binarySearch
static void insertSorted(List<Integer> sorted, int value)
// inserts value at the right place, so the list stays sorted (duplicates allowed)
```
Start from `new ArrayList<>(List.of(10, 20, 30))` and insert `25, 5, 35, 20` one at a time, printing the list after each. Why `- 1`, and not just `-insertionPoint`?

**Test data:**
```java
List<Integer> list = new ArrayList<>(List.of(10, 20, 30));
binarySearch(list, 20)    // 1
binarySearch(list, 25)    // -3: it would go at index 2, and -2 - 1 = -3
binarySearch(list, 5)     // -1: it would go at index 0
insertSorted(list, 25);
insertSorted(list, 5);
insertSorted(list, 35);
insertSorted(list, 20);
list                      // [5, 10, 20, 20, 25, 30, 35]
```

## Q5: Binary search on the answer: integer square root
*Builds on Q2.*
Without `Math.sqrt`, write:
```java
static long floorSqrt(long n)    // floor(sqrt(n)) for any n >= 0; IllegalArgumentException if n is negative
```
by binary searching over the possible *answers* (0 to n), checking `mid * mid <= n` (careful: `mid * mid` can overflow a `long`, so compare `mid <= n / mid` instead). What property must the condition have for this to work?

**Test data:**
```java
floorSqrt(0)                 // 0
floorSqrt(1)                 // 1
floorSqrt(15)                // 3
floorSqrt(16)                // 4
floorSqrt(17)                // 4
floorSqrt(Long.MAX_VALUE)    // 3037000499
floorSqrt(-1)                // throws IllegalArgumentException
```

## Q6: Search in a rotated sorted array
*Builds on Q2.*
A sorted array was rotated at an unknown point, e.g. `[40, 50, 60, 10, 20, 30]`. Write:
```java
static int search(int[] rotated, int target)    // the index of target, or -1; O(log n); no duplicates
```
Hint: at each step, at least one half (`low..mid` or `mid..high`) is in sorted order. Check whether the target lies inside that half.

**Test data:**
```java
int[] rotated = {40, 50, 60, 10, 20, 30};
search(rotated, 40)    // 0
search(rotated, 60)    // 2
search(rotated, 10)    // 3
search(rotated, 30)    // 5
search(rotated, 35)    // -1
```
