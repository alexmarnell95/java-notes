package algorithms.dynamicprogramming.questions.answers;

/**
 * Q4: Grid paths with obstacles.
 *
 * STATE: paths[r][c] = the number of ways to reach cell (r, c).
 * RECURRENCE: you arrive from above or from the left: paths[r][c] = paths[r-1][c] + paths[r][c-1].
 *   A blocked cell has 0 paths.
 * BASE: paths[0][0] = 1 (if it's not blocked). Cells outside the grid count as 0.
 * Fill row by row, so the cells above and to the left are always ready. O(rows * cols).
 *
 * Remember:
 * - 2D DP: the state is a cell, and the recurrence looks at neighbours that are already filled.
 *   The fill ORDER must respect that.
 * - Obstacles = forced zeros. With no obstacles the answer is a binomial coefficient, C(r + c, r).
 */
public final class Q4 {

    static long countPaths(boolean[][] blocked) {
        int rows = blocked.length;
        int cols = blocked[0].length;
        long[][] paths = new long[rows][cols];
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                if (blocked[r][c]) {
                    paths[r][c] = 0;
                } else if (r == 0 && c == 0) {
                    paths[r][c] = 1;
                } else {
                    long fromAbove = r > 0 ? paths[r - 1][c] : 0;
                    long fromLeft = c > 0 ? paths[r][c - 1] : 0;
                    paths[r][c] = fromAbove + fromLeft;
                }
            }
        }
        return paths[rows - 1][cols - 1];
    }

    public static void main(String[] args) {
        System.out.println("3x3 open:    " + countPaths(new boolean[3][3]));   // 6
        boolean[][] grid = new boolean[3][3];
        grid[1][1] = true;                                                     // block the centre
        System.out.println("3x3 centre blocked: " + countPaths(grid));         // 2
        System.out.println("10x10 open:  " + countPaths(new boolean[10][10])); // 48620
    }
}
