# Searching: practice questions

Up to 10 questions, from very easy ("just define it") to medium ("use it to do this"). Later questions may build on earlier answers.
- Model answers: [`answers/`](answers/), one class per question (`Q1.java`, `Q2.java`, ...). Facts worth memorising are listed under **Remember**.
- My attempts: [`attempts/`](attempts/), with matching names, written before looking at the answers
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
Write `indexOf(int[] values, int target)`, which returns the index of the first match, or `-1`. What's its Big-O in the best, worst and average cases? When is linear search the right choice?

## Q2: Binary search
*Builds on Q1.*
Write an iterative `binarySearch(int[] sorted, int target)`. What must be true of the input? What's its Big-O? Why is `mid = low + (high - low) / 2` safer than `(low + high) / 2`? How many steps does it take at most for 1,000,000 elements?

## Q3: First and last occurrence
*Builds on Q2.*
In a sorted array with duplicates, e.g. `[1, 2, 2, 2, 3, 5]`, find the first and last index of a value, still in O(log n). Use them to count how many times the value appears.

## Q4: Insertion point, like `Arrays.binarySearch`
*Builds on Q2.*
Change your binary search so that when the value is missing it returns `-(insertionPoint) - 1`, just like `Arrays.binarySearch`. Use the result to insert into a sorted `List` and keep it sorted. Why `- 1`, and not just `-insertionPoint`?

## Q5: Binary search on the answer: integer square root
*Builds on Q2.*
Without `Math.sqrt`, compute `floor(sqrt(n))` for any non-negative `long` n by binary searching over the possible *answers*. What property must the condition have for this to work?

## Q6: Search in a rotated sorted array
*Builds on Q2.*
A sorted array was rotated at an unknown point, e.g. `[40, 50, 60, 10, 20, 30]`. Find a target in O(log n). Assume no duplicates.
