# Sorting: practice questions

Up to 10 questions, from very easy ("just define it") to medium ("use it to do this"). Later questions may build on earlier answers.
- Model answers: [`answers/`](answers/), one class per question (`Q1.java`, `Q2.java`, ...). Facts worth memorising are listed under **Remember**.
- My attempts: [`attempts/`](attempts/), with matching names, written before looking at the answers
- In the test data, a line with no semicolon is something to print (or work out), and the comment after it is the result to expect.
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

Expected: `[1, 2, 4, 5, 8]`; 1 pass for the sorted array. The reversed one needs 5 passes (or 6, if your loop makes a final pass to check).

## Q3: Insertion sort
*Builds on Q1.*
Write:
```java
static long insertionSort(int[] a)    // sorts a in place; returns the number of comparisons made
```
First sort `{5, 2, 4, 6, 1, 3}`. Then print the comparisons for three arrays of 1,000 elements: sorted (0 to 999), nearly sorted (the same, but with the values at indexes 10 and 500 swapped) and reversed (999 down to 0). Why do real libraries use insertion sort for small arrays?

Expected: 999 comparisons for the sorted array, about 2,000 for the nearly sorted one, and 499,500 for the reversed one.

## Q4: Merge sort
*Builds on Q3 and [recursion](../../recursion/notes/README.md).*
Write:
```java
static void mergeSort(int[] a)                                                   // creates one temp array, then calls:
private static void mergeSort(int[] a, int[] tmp, int low, int high)             // sorts a[low..high]
private static void merge(int[] a, int[] tmp, int low, int mid, int high)        // merges a[low..mid] and a[mid+1..high]
```
Split in half, sort each half recursively, and merge. Test it on the small array below, then on 1,000,000 random numbers (`new Random(1).ints(1_000_000).toArray()`), checking the result against `Arrays.sort` on a copy. Why is it O(n log n) in every case? What does it cost in extra memory? Is it stable?

**Test data:**
```java
int[] a = {38, 27, 43, 3, 9, 82, 10};
mergeSort(a);
a                // [3, 9, 10, 27, 38, 43, 82]
```

## Q5: Quick sort
*Builds on Q4.*
Write:
```java
static void quickSort(int[] a)
private static void quickSort(int[] a, int low, int high)
private static int partition(int[] a, int low, int high)     // returns the pivot's final index
private static void swap(int[] a, int i, int j)
```
Use the Lomuto partition (the pivot at the end; everything smaller moves to the left), with a **random** pivot swapped into the end position first. Test it on the small array below, then time it on an already-sorted array of 100,000 numbers (0 to 99,999): it should take milliseconds.

What's its worst case, and which input causes it with a plain "last element" pivot? How does a random pivot help? Is it stable?

**Test data:**
```java
int[] a = {10, 80, 30, 90, 40, 50, 70};
quickSort(a);
a                // [10, 30, 40, 50, 70, 80, 90]
```

## Q6: Counting sort
*Builds on Q1.*
Write:
```java
static void countingSort(int[] values, int maxValue)    // every value is in 0..maxValue; sorts in place
```
Test it on the small array below. Then sort 1,000,000 random ages from 0 to 120 (`new Random(1).ints(1_000_000, 0, 121).toArray()`) and time it against `Arrays.sort` on a copy. Why can it beat O(n log n)? When can't you use it?

**Test data:**
```java
int[] values = {3, 0, 2, 3, 1};
countingSort(values, 3);
values           // [0, 1, 2, 3, 3]
```

## Q7: A generic, stable sort with a `Comparator`
*Builds on Q4.*
Make your merge sort generic:
```java
static <T> void sort(List<T> list, Comparator<? super T> comparator)    // stable; sorts the list in place
```
(Copying the list into an `Object[]` or `ArrayList` to work on is fine.) With `record Employee(String name, String department)` and staff Dave (IT), Alice (Sales), Carol (IT), Bob (Sales) and Eve (IT): sort by name, then sort the result again by department. Show that, because the sort is stable, names stay in order within each department: `IT Carol, IT Dave, IT Eve, Sales Alice, Sales Bob`.

**Test data:**
```java
List<Employee> staff = new ArrayList<>(List.of(
        new Employee("Dave", "IT"), new Employee("Alice", "Sales"), new Employee("Carol", "IT"),
        new Employee("Bob", "Sales"), new Employee("Eve", "IT")));
```
