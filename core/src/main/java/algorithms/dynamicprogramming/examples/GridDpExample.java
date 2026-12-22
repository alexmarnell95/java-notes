package algorithms.dynamicprogramming.examples;

import java.util.Arrays;

/**
 * DP on a grid: each cell's answer comes from the cells you could have arrived from. Moving only right or down, that's the one above
 * and the one to the left. O(rows x columns).
 *
 *   How many routes?   ADD the two
 *   Cheapest route?    take the MINIMUM of the two, plus this cell's cost
 */
public final class GridDpExample {

    /** The cheapest way from the top-left to the bottom-right. -1 marks a cell you can't enter. */
    static int cheapestRoute(int[][] toll) {
        int rows = toll.length;
        int cols = toll[0].length;
        int[][] cheapest = new int[rows][cols];
        int impossible = 1_000_000;                              // big, but safe to add to (MAX_VALUE would overflow)
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                if (toll[r][c] == -1) {
                    cheapest[r][c] = impossible;
                } else if (r == 0 && c == 0) {
                    cheapest[r][c] = toll[r][c];                 // the start
                } else {
                    int fromAbove = r > 0 ? cheapest[r - 1][c] : impossible;
                    int fromLeft = c > 0 ? cheapest[r][c - 1] : impossible;
                    cheapest[r][c] = Math.min(impossible, toll[r][c] + Math.min(fromAbove, fromLeft));
                }
            }
        }
        return cheapest[rows - 1][cols - 1] == impossible ? -1 : cheapest[rows - 1][cols - 1];
    }

    /** Counting, with one row instead of a whole table: before the update, routes[c] still holds the value from the row above. */
    static long countRoutes(int rows, int cols) {
        long[] routes = new long[cols];
        Arrays.fill(routes, 1);                                  // the top row: only one way, straight along
        for (int r = 1; r < rows; r++) {
            for (int c = 1; c < cols; c++) {                     // column 0 stays 1: straight down
                routes[c] += routes[c - 1];                      // above + left
            }
        }
        return routes[cols - 1];
    }

    public static void main(String[] args) {
        System.out.println(cheapestRoute(new int[][] {{1, 3, 1}, {1, -1, 1}, {4, 2, 1}})); // 7: along the top, 1 + 3 + 1 + 1 + 1
        System.out.println(cheapestRoute(new int[][] {{1, -1}, {-1, 1}}));                 // -1: blocked
        System.out.println(countRoutes(2, 3) + " " + countRoutes(4, 4));                   // 3 20
    }
}
