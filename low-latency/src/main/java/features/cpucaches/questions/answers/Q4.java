package features.cpucaches.questions.answers;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Random;

/**
 * Q4: Sequential vs random access, and prefetching.
 *
 * The HARDWARE PREFETCHER watches the addresses a core reads. When it spots a pattern (the next line, or
 * a fixed stride), it fetches the next lines BEFORE you ask for them. A sequential scan therefore almost
 * never waits for memory: it runs at memory BANDWIDTH (gigabytes per second), not latency.
 *
 * Random order: the same additions, but the prefetcher can't guess the next address, so nearly every read
 * pays the latency of a cache miss (Q3). Several times slower.
 *
 * LinkedList vs ArrayList: both are "in order", but a LinkedList is a chain of Node objects, each
 * pointing to the next (and to a separate Integer). The CPU can't know the next address until it has
 * loaded the current node: a pointer chase. Nodes allocated one after another are often close together
 * in memory at first, which helps, but they scatter as the GC moves things and the list is modified.
 * ArrayList holds an array of references (sequential), though each Integer is still a separate object.
 * int[] is best of all: the values themselves, packed 16 per cache line.
 *
 * Remember:
 * - Sequential access is fast because the prefetcher hides memory latency. Random access can't be hidden.
 * - Arrays beat linked structures: no pointer chasing, and 16 ints per cache line.
 * - "Same big-O" can still be 10 times apart because of memory access patterns.
 */
public final class Q4 {

    static final int N = 10_000_000;

    static long best(Runnable task) {
        long best = Long.MAX_VALUE;
        for (int run = 0; run < 5; run++) {
            long start = System.nanoTime();
            task.run();
            best = Math.min(best, System.nanoTime() - start);
        }
        return best / 1_000_000;
    }

    static long sink;

    public static void main(String[] args) {
        int[] values = new int[N];
        int[] sequentialIndex = new int[N];
        for (int i = 0; i < N; i++) {
            values[i] = i;
            sequentialIndex[i] = i;
        }
        int[] randomIndex = sequentialIndex.clone();
        Random random = new Random(1);
        for (int i = N - 1; i > 0; i--) {
            int j = random.nextInt(i + 1);
            int tmp = randomIndex[i];
            randomIndex[i] = randomIndex[j];
            randomIndex[j] = tmp;
        }
        System.out.println("int[] via in-order indexes:   " + best(() -> sink = sumVia(values, sequentialIndex)) + " ms");
        System.out.println("int[] via shuffled indexes:   " + best(() -> sink = sumVia(values, randomIndex)) + " ms");

        List<Integer> arrayList = new ArrayList<>(N);
        for (int i = 0; i < N; i++) {
            arrayList.add(i);
        }
        List<Integer> linkedList = new LinkedList<>(arrayList);
        System.out.println("ArrayList<Integer>:           " + best(() -> sink = sumList(arrayList)) + " ms");
        System.out.println("LinkedList<Integer>:          " + best(() -> sink = sumList(linkedList)) + " ms");
        Collections.shuffle(arrayList, new Random(2));   // same list, but the Integers are now scattered
        System.out.println("ArrayList, shuffled Integers: " + best(() -> sink = sumList(arrayList)) + " ms");
        // int[] via in-order indexes:     5 ms
        // int[] via shuffled indexes:   70 ms   (the same additions, in a random order)
        // ArrayList<Integer>:           15 ms
        // LinkedList<Integer>:          65 ms   (pointer chasing, node by node)
        // ArrayList, shuffled Integers: 136 ms  (every element points somewhere random)
    }

    static long sumVia(int[] values, int[] order) {
        long total = 0;
        for (int index : order) {
            total += values[index];
        }
        return total;
    }

    static long sumList(List<Integer> list) {
        long total = 0;
        for (Integer value : list) {
            total += value;
        }
        return total;
    }
}
