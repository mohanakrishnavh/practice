package dsa.dynamicprogramming.twodimentionalarray;

import java.util.Arrays;

public class MinimumPathSum {
    /**
     * Plain recursion, no caching: tries both ways into every cell.
     *
     * <p>Time Complexity: O(2^(m + n)) - the same cells are solved again and again
     * <p>Space Complexity: O(m + n) - recursion stack
     *
     * @param grid {@code m x n} grid of non-negative costs
     * @return minimum cost of a right/down path from the top-left to the bottom-right cell
     */
    public int minPathSumRecursive(int[][] grid) {
        return minPathSumRecursive(grid, grid.length - 1, grid[0].length - 1);
    }

    /**
     * Recursive helper: minimum cost from {@code (0, 0)} to {@code (i, j)}, including both cells.
     * A cell outside the grid can't be reached, so it costs {@code Integer.MAX_VALUE}.
     */
    private int minPathSumRecursive(int[][] grid, int i, int j) {
        if (i == 0 && j == 0) {
            return grid[i][j];
        }

        int up = Integer.MAX_VALUE, left = Integer.MAX_VALUE;
        if (i > 0) up = grid[i][j] + minPathSumRecursive(grid, i - 1, j);
        if (j > 0) left = grid[i][j] + minPathSumRecursive(grid, i, j - 1);

        return Math.min(up, left);
    }

    public int minPathSum(int[][] grid) {
        int m = grid.length, n = grid[0].length;
        int[][] dp = new int[m][n];
        for (int i = 0; i < m; i++) {
            Arrays.fill(dp[i], -1);
        }

        return minPathSum(grid, m - 1, n - 1, dp);
    }

    private int minPathSum(int[][] grid, int i, int j, int[][] dp) {
        if (i == 0 && j == 0) {
            return grid[i][j];
        }

        if (i < 0 || j < 0) {
            return Integer.MAX_VALUE;
        }

        if (dp[i][j] != -1) {
            return dp[i][j];
        }

        int up = Integer.MAX_VALUE, left = Integer.MAX_VALUE;
        if(i > 0) up = grid[i][j] + minPathSum(grid, i - 1, j, dp);
        if (j > 0) left = grid[i][j] + minPathSum(grid, i, j - 1, dp);

        dp[i][j] = Math.min(up, left);

        return dp[i][j];
    }

    /**
     * Tabulation (bottom-up): fills {@code dp[i][j]}, the minimum cost to reach {@code (i, j)},
     * row by row from the top-left. Each cell adds its own cost to the cheaper of the cell above
     * and the cell to the left; a neighbour outside the grid is skipped.
     *
     * <p>Time Complexity: O(m * n) - each cell is computed once
     * <p>Space Complexity: O(m * n) - DP table
     *
     * @param grid {@code m x n} grid of non-negative costs
     * @return minimum cost of a right/down path from the top-left to the bottom-right cell
     */
    public int minPathSumTabulation(int[][] grid) {
        int m = grid.length, n = grid[0].length;
        int[][] dp = new int[m][n];

        for (int i = 0; i < m; i++) {
            for (int j = 0; j < n; j++) {
                if (i == 0 && j == 0) {
                    dp[i][j] = grid[i][j];
                } else {
                    int up = Integer.MAX_VALUE, left = Integer.MAX_VALUE;
                    if (i > 0) up = grid[i][j] + dp[i - 1][j];
                    if (j > 0) left = grid[i][j] + dp[i][j - 1];

                    dp[i][j] = Math.min(up, left);
                }
            }
        }

        return dp[m - 1][n - 1];
    }

    public int minPathSumOptimized(int[][] grid) {
        int m = grid.length;
        int n = grid[0].length;
        int[] prev = new int[n];

        for (int i = 0; i < m; i++) {
            int[] current = new int[n];

            for (int j = 0; j < n; j++) {
                if (i == 0 && j == 0) {
                    current[j] = grid[i][j];
                } else {
                    int up = Integer.MAX_VALUE; int left = Integer.MAX_VALUE;
                    if (i > 0) up = grid[i][j] + prev[j];
                    if (j > 0) left = grid[i][j] + current[j - 1];

                    current[j] = Math.min(up, left);
                }
            }

            prev = current;
        }

        return prev[n - 1];
    }

    public static void main(String[] args) {
        int[][][] grids = {
                {{1, 3, 1}, {1, 5, 1}, {4, 2, 1}},          // Example 1: 1 -> 3 -> 1 -> 1 -> 1
                {{1, 2, 3}, {4, 5, 6}},                     // Example 2: 1 -> 2 -> 3 -> 6
                {{5}},                                      // a single cell
                {{1, 2, 3}},                                // a single row: only moves right
                {{1}, {2}, {3}},                            // a single column: only moves down
                {{0, 0}, {0, 0}},                           // all zeros
                {{1, 2}, {1, 1}},                           // down first is cheaper
                {{1, 9, 1, 1}, {1, 9, 1, 9}, {1, 1, 1, 1}}, // go down the left edge, then along the bottom
        };
        int[] expected = {7, 12, 5, 6, 6, 0, 3, 6};

        MinimumPathSum solver = new MinimumPathSum();
        for (int t = 0; t < grids.length; t++) {
            int rec = solver.minPathSumRecursive(grids[t]);
            int memo = solver.minPathSum(grids[t]);
            int tab = solver.minPathSumTabulation(grids[t]);
            int opt = solver.minPathSumOptimized(grids[t]);
            boolean ok = rec == expected[t] && memo == expected[t] && tab == expected[t] && opt == expected[t];
            System.out.println((ok ? "PASS" : "FAIL") + " - " + Arrays.deepToString(grids[t]) + " (expected "
                    + expected[t] + ", rec " + rec + ", memo " + memo + ", tab " + tab + ", opt " + opt + ")");
        }
    }
}
