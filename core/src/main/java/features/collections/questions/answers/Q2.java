package features.collections.questions.answers;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;

/**
 * Q2: ArrayList vs LinkedList.
 *
 *                     ArrayList                  LinkedList
 *   get(i)            O(1)                       O(n): walks from one end
 *   add(e) at end     O(1) amortised*            O(1)
 *   add(0, e)         O(n): shifts everything    O(1)
 *   memory            compact array              a node object per element (~3x more)
 *
 *   *amortised: occasionally the array is full and is copied into one ~1.5x bigger. Averaged over all
 *    adds, the cost is still O(1).
 *
 * Use ArrayList by default. In practice it's faster than LinkedList for almost everything, even
 * insertions in the middle, because copying a contiguous array is very fast and CPU-cache friendly,
 * while following node pointers isn't.
 *
 * Remember:
 * - ArrayList is the default List. If you need fast adds/removes at BOTH ends, use ArrayDeque (Q7), not
 *   LinkedList.
 * - If you know roughly how many elements there will be, pass it in: new ArrayList<>(10_000). This
 *   avoids repeated resizing.
 */
public final class Q2 {

    static long timeGets(List<Integer> list) {
        long start = System.nanoTime();
        long sum = 0;
        for (int i = 0; i < list.size(); i++) {
            sum += list.get(i);
        }
        if (sum < 0) {
            System.out.println(sum); // stops the JIT from treating the loop as dead code
        }
        return (System.nanoTime() - start) / 1_000_000;
    }

    public static void main(String[] args) {
        List<Integer> arrayList = new ArrayList<>();
        List<Integer> linkedList = new LinkedList<>();
        for (int i = 0; i < 50_000; i++) {
            arrayList.add(i);
            linkedList.add(i);
        }
        System.out.println("get(i) loop, ArrayList:  " + timeGets(arrayList) + " ms");
        System.out.println("get(i) loop, LinkedList: " + timeGets(linkedList) + " ms (O(n) per get)");
    }
}
