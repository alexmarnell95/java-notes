package algorithms.sorting.questions.answers;

/**
 * Q1: Sorting vocabulary and the JDK's sorts.
 *
 * STABLE: equal elements keep their original relative order. That matters when sorting by one key
 *   after another (Q7).
 * IN-PLACE: needs only O(1) (or O(log n)) extra memory, sorting inside the array itself.
 * COMPARISON SORT: only uses compare(a, b). These can never beat O(n log n) in general. Counting and
 *   radix sort aren't comparison sorts, which is how they beat it (Q6).
 *
 *                 best        average      worst        stable  in-place
 *   bubble        O(n)*       O(n^2)       O(n^2)       yes     yes        * with the early exit
 *   insertion     O(n)        O(n^2)       O(n^2)       yes     yes
 *   merge         O(n log n)  O(n log n)   O(n log n)   yes     no (O(n) extra)
 *   quick         O(n log n)  O(n log n)   O(n^2)       no      yes (O(log n) stack)
 *   heap          O(n log n)  O(n log n)   O(n log n)   no      yes        (see heap)
 *
 * JDK: Arrays.sort(int[]) uses DUAL-PIVOT QUICKSORT. It's fast and in place, and stability doesn't
 * matter for primitives: two equal ints are indistinguishable. Arrays.sort(Object[]),
 * Collections.sort and List.sort use TIMSORT, a merge/insertion hybrid that's STABLE and very fast on
 * partly sorted data. Objects need stability, because equal keys may be different objects.
 *
 * Remember:
 * - Primitives -> dual-pivot quicksort (not stable, doesn't matter). Objects -> TimSort (stable).
 * - O(n log n) is the limit for comparison sorts.
 */
public final class Q1 {

    public static void main(String[] args) {
        System.out.println("See the comment above: this question is about definitions.");
    }
}
