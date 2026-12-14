package algorithms.graph.questions.answers;

/**
 * Q6: A grid as a graph: counting islands.
 *
 * Each cell is a vertex, and its up, down, left and right cells are its neighbours. The edges are
 * implied by the coordinates, so there's no adjacency list. Counting islands is counting CONNECTED
 * COMPONENTS of land (Q4): scan every cell, and each time you find unvisited land, count one island and
 * flood-fill (DFS) all the land connected to it.
 * O(rows * cols): each cell is visited a constant number of times.
 *
 * Remember:
 * - Grids are graphs. Use direction arrays (dr, dc) for the neighbours, and check the bounds first.
 * - Marking cells as visited IN the grid (land -> water) saves a separate visited array, but changes the
 *   input. Copy it first if the caller still needs it.
 * - Flood fill is how paint-bucket tools, Minesweeper and Go capture-checking work.
 */
public final class Q6 {

    private static final int[] DR = {-1, 1, 0, 0};
    private static final int[] DC = {0, 0, -1, 1};

    static int countIslands(char[][] grid) {
        int islands = 0;
        for (int r = 0; r < grid.length; r++) {
            for (int c = 0; c < grid[r].length; c++) {
                if (grid[r][c] == '1') {
                    islands++;
                    sink(grid, r, c);           // mark the whole island as visited
                }
            }
        }
        return islands;
    }

    private static void sink(char[][] grid, int r, int c) {
        if (r < 0 || c < 0 || r >= grid.length || c >= grid[r].length || grid[r][c] != '1') {
            return;
        }
        grid[r][c] = '0';
        for (int d = 0; d < 4; d++) {
            sink(grid, r + DR[d], c + DC[d]);
        }
    }

    public static void main(String[] args) {
        String[] map = {
                "11000",
                "11001",
                "00100",
                "00011"};
        char[][] grid = new char[map.length][];
        for (int i = 0; i < map.length; i++) {
            grid[i] = map[i].toCharArray();
        }
        System.out.println(countIslands(grid) + " islands");   // 4 islands
    }
}
