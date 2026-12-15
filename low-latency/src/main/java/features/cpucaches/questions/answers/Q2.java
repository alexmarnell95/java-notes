package features.cpucaches.questions.answers;

/**
 * Q2: Row-by-row vs column-by-column.
 *
 * Java has no true 2D arrays. An int[4000][4000] is an array of 4,000 references, each pointing to a
 * separate int[4000] (a row). Each row's values are next to each other in memory, but different rows can
 * be anywhere.
 *
 * Row by row (grid[row][col], col in the inner loop): reads each row from start to end, using all 16
 * ints of every cache line it loads, in an order the prefetcher can predict (Q4).
 * Column by column (row in the inner loop): every read is in a DIFFERENT row, so it lands on a different
 * cache line. It uses 4 bytes of each 64-byte line, and by the time the loop comes back for the next
 * column, the line has usually been evicted. Several times slower, for exactly the same additions.
 *
 * Remember:
 * - Put the index that changes fastest LAST: grid[row][col] with col in the inner loop.
 * - Java 2D arrays are arrays of separate row arrays. For big grids, a 1D array with index
 *   row * width + col is faster still (one block of memory, one bounds check).
 */
public final class Q2 {

    static final int N = 4_000;

    static long rowByRow(int[][] grid) {
        long total = 0;
        for (int row = 0; row < N; row++) {
            for (int col = 0; col < N; col++) {
                total += grid[row][col];
            }
        }
        return total;
    }

    static long columnByColumn(int[][] grid) {
        long total = 0;
        for (int col = 0; col < N; col++) {
            for (int row = 0; row < N; row++) {
                total += grid[row][col];
            }
        }
        return total;
    }

    static long bestMillis(java.util.function.ToLongFunction<int[][]> sum, int[][] grid) {
        long best = Long.MAX_VALUE;
        for (int run = 0; run < 5; run++) {
            long start = System.nanoTime();
            sum.applyAsLong(grid);
            best = Math.min(best, System.nanoTime() - start);
        }
        return best / 1_000_000;
    }

    public static void main(String[] args) {
        int[][] grid = new int[N][N];
        for (int[] row : grid) {
            java.util.Arrays.fill(row, 1);
        }
        System.out.println("row by row:       " + bestMillis(Q2::rowByRow, grid) + " ms");
        System.out.println("column by column: " + bestMillis(Q2::columnByColumn, grid) + " ms");
        // row by row:         4 ms
        // column by column: 126 ms   (30 times slower: the same work, in a different order)
    }
}
