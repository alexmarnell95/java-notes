package features.garbagefree.questions.answers;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.openjdk.jol.info.GraphLayout;
import support.Jvm;

/**
 * Q3: Primitive collections instead of boxed ones.
 *
 * ArrayList<Integer> stores REFERENCES to Integer objects. Adding a value above 127 allocates a 16-byte
 * Integer, plus a 4-byte slot in the array: 20+ bytes per value, and two places in memory to visit when
 * reading it (cpucaches Q4/Q5). An IntList stores the ints themselves in an int[]: 4 bytes per value,
 * and NO allocation at all once its capacity is big enough.
 *
 * Both grow by copying into a bigger array, which allocates. Pre-size them (new IntList(expected)) so
 * the hot path never grows.
 *
 * Libraries: Agrona (IntArrayList, Int2IntHashMap...), Eclipse Collections, fastutil, HPPC. Each
 * avoids boxing for primitive keys and values (see libraries/agrona, and algorithms/primitivemap).
 *
 * Remember:
 * - Boxed collections allocate per element (above 127), and use ~5 times the memory.
 * - Use primitive collections (int[], Agrona, fastutil...) for hot data.
 * - Pre-size collections so they never grow on the hot path.
 */
public final class Q3 {

    /** A minimal growable list of ints. */
    static final class IntList {
        private int[] values;
        private int size;

        IntList(int initialCapacity) {
            values = new int[initialCapacity];
        }

        void add(int value) {
            if (size == values.length) {
                values = Arrays.copyOf(values, size * 2);     // grows: allocates (avoid on the hot path)
            }
            values[size++] = value;
        }

        int get(int index) {
            if (index >= size) {
                throw new IndexOutOfBoundsException(index);
            }
            return values[index];
        }

        int size() {
            return size;
        }

        void clear() {
            size = 0;                                          // keeps the array for reuse
        }
    }

    public static void main(String[] args) {
        int n = 1_000_000;
        List<Integer> boxed = new ArrayList<>(n);
        IntList primitive = new IntList(n);
        for (int round = 0; round < 3; round++) {             // warm up, reusing the same lists
            boxed.clear();
            primitive.clear();
            for (int i = 0; i < n; i++) {
                boxed.add(i + 1_000);
                primitive.add(i + 1_000);
            }
        }

        boxed.clear();
        long before = Jvm.allocatedBytes();
        for (int i = 0; i < n; i++) {
            boxed.add(i + 1_000);
        }
        long boxedBytes = Jvm.allocatedBytes() - before;

        primitive.clear();
        before = Jvm.allocatedBytes();
        for (int i = 0; i < n; i++) {
            primitive.add(i + 1_000);
        }
        long primitiveBytes = Jvm.allocatedBytes() - before;

        System.out.printf("adding %,d values: ArrayList<Integer> allocated %,12d bytes%n", n, boxedBytes);
        System.out.printf("adding %,d values: IntList allocated            %,12d bytes%n", n, primitiveBytes);
        System.out.printf("memory held: ArrayList<Integer> %,d bytes, IntList %,d bytes%n",
                GraphLayout.parseInstance(boxed).totalSize(), GraphLayout.parseInstance(primitive).totalSize());
        // adding 1,000,000 values: ArrayList<Integer> allocated   16,000,000 bytes   (one Integer each)
        // adding 1,000,000 values: IntList allocated                       0 bytes
        // memory held: ArrayList<Integer> 20,000,040 bytes, IntList 4,000,040 bytes
    }
}
