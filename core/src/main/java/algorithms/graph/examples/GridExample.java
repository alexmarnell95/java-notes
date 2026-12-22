package algorithms.graph.examples;

import java.util.Arrays;

/**
 * A grid is a graph you don't need to build: each cell is a vertex, and its neighbours are the cells up, down, left and right. Two
 * small arrays hold the row and column offsets, so one loop covers all four directions.
 *
 * To avoid visiting a cell twice, use a visited array, or (as here) mark the cell itself: it changes the caller's grid, so pass a
 * copy if they still need it. Check the edges of the grid BEFORE reading the cell.
 */
public final class GridExample {

    private static final int[] ROW = {-1, 1, 0, 0};
    private static final int[] COL = {0, 0, -1, 1};

    /** The size of the biggest lake: a group of '~' cells joined up, down, left or right. */
    static int biggestLake(String... rows) {
        char[][] grid = Arrays.stream(rows).map(String::toCharArray).toArray(char[][]::new);
        int biggest = 0;
        for (int r = 0; r < grid.length; r++) {
            for (int c = 0; c < grid[r].length; c++) {
                if (grid[r][c] == '~') {                         // water we haven't visited: a new lake
                    biggest = Math.max(biggest, drain(grid, r, c));
                }
            }
        }
        return biggest;
    }

    /** DFS: empties the whole lake, and returns how many cells it had. */
    private static int drain(char[][] grid, int r, int c) {
        if (r < 0 || r >= grid.length || c < 0 || c >= grid[r].length || grid[r][c] != '~') {
            return 0;                                            // off the grid, land, or already drained
        }
        grid[r][c] = '.';                                        // mark it BEFORE going further
        int cells = 1;
        for (int d = 0; d < 4; d++) {
            cells += drain(grid, r + ROW[d], c + COL[d]);
        }
        return cells;
    }

    public static void main(String[] args) {
        System.out.println(biggestLake(
                "~~...",
                "~..~.",
                "..~~~"));                                       // the lakes have 3 and 4 cells
        System.out.println(biggestLake("..."));                  // 0
    }
}
