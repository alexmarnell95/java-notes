package features.cpucaches.examples;

/**
 * Loop order matters: go along each row (memory order), not down each column.
 */
public final class CacheFriendlyLoopExample {

    public static void main(String[] args) {
        int[][] grid = new int[2_000][2_000];

        long total = 0;
        for (int row = 0; row < grid.length; row++) {           // outer: rows
            for (int col = 0; col < grid[row].length; col++) {  // inner: along one row (contiguous memory)
                total += grid[row][col];
            }
        }
        System.out.println(total);                              // 0

        int width = 2_000;
        int[] flat = new int[width * 2_000];                    // even better: one block, index = row * width + col
        flat[5 * width + 7] = 42;
        System.out.println(flat[5 * width + 7]);                // 42
    }
}
