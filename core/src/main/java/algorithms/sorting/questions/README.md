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

## Q1: Sorting vocabulary and the JDK's sorts
What do *stable*, *in-place* and *comparison sort* mean? Give the best, average and worst Big-O of bubble, insertion, merge and quick sort. Which algorithms does `Arrays.sort` use for `int[]` and for `Object[]`, and why are they different?

## Q2: Bubble sort
*Builds on Q1.*
Implement bubble sort on an `int[]`. Add the "no swaps means sorted" early exit, and count the passes needed for an already-sorted array and for a reversed one.

## Q3: Insertion sort
*Builds on Q1.*
Implement insertion sort. Count the comparisons for a sorted, a nearly sorted and a reversed array of 1,000 elements. Why do real libraries use insertion sort for small arrays?

## Q4: Merge sort
*Builds on Q3 and [recursion](../../recursion/notes/README.md).*
Implement merge sort: split in half, sort each half recursively, and merge. Why is it O(n log n) in every case? What does it cost in extra memory? Is it stable?

## Q5: Quick sort
*Builds on Q4.*
Implement quick sort with a partition step. What's its worst case, and which input causes it with a "last element" pivot? How does a random pivot help? Is it stable?

## Q6: Counting sort
*Builds on Q1.*
Sort 1,000,000 ages (0–120) with counting sort in O(n + k). Why can it beat O(n log n)? When can't you use it?

## Q7: A generic, stable sort with a `Comparator`
*Builds on Q4.*
Make your merge sort generic, as `<T> void sort(List<T> list, Comparator<? super T> comparator)`. Sort employees by name, then sort the result again by department. Show that, because the sort is stable, names stay in order within each department.
