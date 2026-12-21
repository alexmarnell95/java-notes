# Sorting: practice questions

Up to 10 questions, from very easy ("just define it") to medium ("use it to do this"). Later questions may build on earlier answers.
- Model answers: [`answers/`](answers/), one class per question (`Q1.java`, `Q2.java`, ...). Facts worth memorising are listed under **Remember**.
- My attempts: [`attempts/`](attempts/), with matching names, written before looking at the answers
- Reference implementation: [`examples/`](../examples/)

| # | Topic | Difficulty | Builds on |
|---|---|---|---|
| 1 | Sorting vocabulary and the JDK's sorts | Very easy | |
| 2 | Bubble sort | Easy | Q1 |
| 3 | Insertion sort | Easy | Q1 |
| 4 | Merge sort | Medium | Q3, [recursion](../../recursion/notes/README.md) |
| 5 | Quick sort | Medium | Q4 |
| 6 | Counting sort | Easy–medium | Q1 |
| 7 | A generic, stable sort with a `Comparator` | Medium | Q4 |

---

All sorts here sort an `int[]` **in place** (they change the array they're given), except Q7. Print the array before and after.

## Q1: Sorting vocabulary and the JDK's sorts
What do *stable*, *in-place* and *comparison sort* mean? Give the best, average and worst Big-O of bubble, insertion, merge and quick sort. Which algorithms does `Arrays.sort` use for `int[]` and for `Object[]`, and why are they different? Answer in comments.

## Q2: Bubble sort
*Builds on Q1.*
Write:
```java
static int bubbleSort(int[] a)    // sorts a in place; returns the number of passes made
```
Add the "no swaps in a pass means it's sorted" early exit. Sort `{5, 1, 4, 2, 8}`, then print the passes needed for an already-sorted array (`{1, 2, 3, 4, 5, 6}`) and a reversed one (`{6, 5, 4, 3, 2, 1}`).

## Q3: Insertion sort
*Builds on Q1.*
Write:
```java
static long insertionSort(int[] a)    // sorts a in place; returns the number of comparisons made
```
Print the comparisons for a sorted, a nearly sorted (sorted with a couple of pairs swapped) and a reversed array of 1,000 elements. Why do real libraries use insertion sort for small arrays?

## Q4: Merge sort
*Builds on Q3 and [recursion](../../recursion/notes/README.md).*
Write:
```java
static void mergeSort(int[] a)                                                   // creates one temp array, then calls:
private static void mergeSort(int[] a, int[] tmp, int low, int high)             // sorts a[low..high]
private static void merge(int[] a, int[] tmp, int low, int mid, int high)        // merges a[low..mid] and a[mid+1..high]
```
Split in half, sort each half recursively, and merge. Test it on a random array of 1,000,000 numbers and check the result against `Arrays.sort`. Why is it O(n log n) in every case? What does it cost in extra memory? Is it stable?

## Q5: Quick sort
*Builds on Q4.*
Write:
```java
static void quickSort(int[] a)
private static void quickSort(int[] a, int low, int high)
private static int partition(int[] a, int low, int high)     // returns the pivot's final index
private static void swap(int[] a, int i, int j)
```
Use the Lomuto partition (the pivot at the end; everything smaller moves to the left), with a **random** pivot swapped into the end position first. Test it on a small array, then time it on an already-sorted array of 100,000 numbers.

What's its worst case, and which input causes it with a plain "last element" pivot? How does a random pivot help? Is it stable?

## Q6: Counting sort
*Builds on Q1.*
Write:
```java
static void countingSort(int[] values, int maxValue)    // every value is in 0..maxValue; sorts in place
```
Sort 1,000,000 random ages (0–120) and time it against `Arrays.sort` on a copy. Why can it beat O(n log n)? When can't you use it?

## Q7: A generic, stable sort with a `Comparator`
*Builds on Q4.*
Make your merge sort generic:
```java
static <T> void sort(List<T> list, Comparator<? super T> comparator)    // stable; sorts the list in place
```
(Copying the list into an `Object[]` or `ArrayList` to work on is fine.) With `record Employee(String name, String department)` and staff Dave (IT), Alice (Sales), Carol (IT), Bob (Sales) and Eve (IT): sort by name, then sort the result again by department. Show that, because the sort is stable, names stay in order within each department: `IT Carol, IT Dave, IT Eve, Sales Alice, Sales Bob`.
