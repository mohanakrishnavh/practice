package dsa.dynamicprogramming.twodimentionalarray;

import java.util.Arrays;

/**
 * Unique Paths II Problem (LeetCode 63).
 *
 * <p>Extension of {@link UniquePaths} where some cells are blocked. A robot starts in the top-left
 * cell of an {@code m x n} grid and wants to reach the bottom-right cell, moving only right or
 * down. Cells with {@code 1} are obstacles that no path may pass through; cells with {@code 0} are
 * free. Count the number of distinct paths.
 *
 * <p><b>Idea:</b> same recurrence as Unique Paths: a free cell {@code (i, j)} is reached from the
 * cell above or the cell to the left, so {@code paths(i, j) = paths(i - 1, j) + paths(i, j - 1)},
 * with {@code paths(0, 0) = 1}. The only change is that an obstacle cell has 0 paths, so it adds
 * nothing to the cells after it. This also covers the edge cases: if the start or the end is an
 * obstacle the answer is 0, and an obstacle in the first row or column cuts off every cell
 * beyond it on that row or column.
 *
 * <p>This implementation provides three approaches:
 * <ul>
 *   <li>Recursion with Memoization - O(m * n) time, O(m * n) space</li>
 *   <li>Tabulation - O(m * n) time, O(m * n) space</li>
 *   <li>Space Optimization - O(m * n) time, O(n) space</li>
 * </ul>
 *
 * <p>Example: in a 3 x 3 grid with an obstacle in the centre there are 2 paths:
 * Right -&gt; Right -&gt; Down -&gt; Down and Down -&gt; Down -&gt; Right -&gt; Right.
 *
 * @author Mohanakrishna, Vanamala Hariprasad
 * @version 1.0
 * @see UniquePaths
 * @see leetcode.LC0063_UniquePathsII
 */
public class UniquePathsII {

    /**
     * Counts the obstacle-free paths using recursion with memoization (top-down DP).
     *
     * <p>Starts the recursion at the bottom-right cell and works back towards the start, caching
     * each cell's answer in {@code dp} (-1 means not computed yet).
     *
     * <p>Time Complexity: O(m * n) - each cell is computed once
     * <p>Space Complexity: O(m * n) - DP table, plus O(m + n) recursion stack
     *
     * @param obstacleGrid {@code m x n} grid where {@code 1} is an obstacle and {@code 0} is free
     * @return number of unique paths from the top-left to the bottom-right cell
     */
    public int uniquePathsWithObstaclesMemoization(int[][] obstacleGrid) {
        int m = obstacleGrid.length;
        int n = obstacleGrid[0].length;
        int[][] dp = new int[m][n];
        for (int[] row : dp) {
            Arrays.fill(row, -1);
        }

        return countPaths(m - 1, n - 1, obstacleGrid, dp);
    }

    /**
     * Recursive helper: number of obstacle-free paths from {@code (0, 0)} to cell {@code (i, j)}.
     *
     * <p>Base cases, in this order:
     * <ul>
     *   <li>a cell outside the grid ({@code i < 0} or {@code j < 0}) has 0 paths;</li>
     *   <li>an obstacle has 0 paths. This is checked before the start cell, so a blocked start
     *       gives 0;</li>
     *   <li>the start cell has 1 path.</li>
     * </ul>
     * Otherwise adds the paths into the cell above and the cell to the left, and stores the sum in
     * {@code dp[i][j]}.
     *
     * @param i            row index
     * @param j            column index
     * @param obstacleGrid grid where {@code 1} is an obstacle and {@code 0} is free
     * @param dp           memoization table; {@code dp[i][j] == -1} means cell {@code (i, j)} is not
     *                     computed yet
     * @return number of obstacle-free paths from {@code (0, 0)} to {@code (i, j)}
     */
    private int countPaths(int i, int j, int[][] obstacleGrid, int[][] dp) {
        if (i < 0 || j < 0 || obstacleGrid[i][j] == 1) {
            return 0;
        }

        if (i == 0 && j == 0) {
            return 1;
        }

        if (dp[i][j] != -1) {
            return dp[i][j];
        }

        int up = countPaths(i - 1, j, obstacleGrid, dp);
        int left = countPaths(i, j - 1, obstacleGrid, dp);

        dp[i][j] = up + left;
        return dp[i][j];
    }

    /**
     * Counts the obstacle-free paths using tabulation (bottom-up DP).
     *
     * <p>Fills {@code dp} row by row from the top-left, where {@code dp[i][j]} is the number of
     * paths to cell {@code (i, j)}. An obstacle is 0 (checked first, so a blocked start gives 0),
     * the start cell is 1, and every other cell adds the cell above (0 in the first row) and the
     * cell to the left (0 in the first column).
     *
     * <p>Time Complexity: O(m * n) - each cell is computed once
     * <p>Space Complexity: O(m * n) - DP table
     *
     * @param obstacleGrid {@code m x n} grid where {@code 1} is an obstacle and {@code 0} is free
     * @return number of unique paths from the top-left to the bottom-right cell
     */
    public int uniquePathsWithObstaclesTabulation(int[][] obstacleGrid) {
        int m = obstacleGrid.length;
        int n = obstacleGrid[0].length;
        int[][] dp = new int[m][n];

        for (int i = 0; i < m; i++) {
            for (int j = 0; j < n; j++) {
                if (obstacleGrid[i][j] == 1) {
                    dp[i][j] = 0;
                } else if (i == 0 && j == 0) {
                    dp[i][j] = 1;
                } else {
                    int up = 0, left = 0;
                    if (i > 0) up = dp[i - 1][j];
                    if (j > 0) left = dp[i][j - 1];

                    dp[i][j] = up + left;
                }
            }
        }

        return dp[m - 1][n - 1];
    }

    /**
     * Counts the obstacle-free paths using the space-optimized approach.
     *
     * <p>Same recurrence as {@link #uniquePathsWithObstaclesTabulation(int[][])}, but only keeps
     * two rows instead of the whole table: {@code prev} holds the path counts for row {@code i - 1}
     * and {@code current} is filled for row {@code i} from left to right. For each cell:
     * <ul>
     *   <li>an obstacle has 0 paths. This is checked first, so a blocked start also gives 0;</li>
     *   <li>the start cell {@code (0, 0)} has 1 path;</li>
     *   <li>otherwise the count is {@code up = prev[j]} (0 in the first row) plus
     *       {@code left = current[j - 1]} (0 in the first column).</li>
     * </ul>
     * After the last row, {@code prev[n - 1]} is the count for the bottom-right cell.
     *
     * <p>Time Complexity: O(m * n) - each cell is computed once
     * <p>Space Complexity: O(n) - two rows of length n
     *
     * @param obstacleGrid {@code m x n} grid where {@code 1} is an obstacle and {@code 0} is free
     * @return number of unique paths from the top-left to the bottom-right cell
     */
    public int uniquePathsWithObstacles(int[][] obstacleGrid) {
        int m = obstacleGrid.length;
        int n = obstacleGrid[0].length;
        int[] prev = new int[n];

        for (int i = 0; i < m; i++) {
            int[] current = new int[n];
            for (int j = 0; j < n; j++) {
                if (obstacleGrid[i][j] == 1) {
                    current[j] = 0;
                } else if (i == 0 && j == 0) {
                    current[j] = 1;
                } else {
                    int up = 0, left = 0;
                    if (i > 0) up = prev[j];
                    if (j > 0) left = current[j - 1];

                    current[j] = up + left;
                }
            }

            prev = current;
        }

        return prev[n - 1];
    }

    /**
     * Test driver covering the LeetCode examples and edge cases for all three approaches.
     *
     * @param args unused command-line arguments
     */
    public static void main(String[] args) {
        int[][][] grids = {
                {{0, 0, 0}, {0, 1, 0}, {0, 0, 0}},  // Example 1: obstacle in the centre
                {{0, 1}, {0, 0}},                   // Example 2
                {{0, 0, 0}, {0, 0, 0}, {0, 0, 0}},  // no obstacles: same as Unique Paths (6)
                {{1}},                              // the start is an obstacle
                {{0, 0}, {0, 1}},                   // the end is an obstacle
                {{0}},                              // a single free cell
                {{0, 1}, {1, 0}},                   // both ways out of the start are blocked
                {{0, 1, 0}, {0, 0, 0}},             // first-row obstacle cuts off the rest of the row
                {{0, 1, 0}},                        // a single row with an obstacle
                {{0}, {0}, {0}},                    // a single column
        };
        int[] expected = {2, 1, 6, 0, 0, 1, 0, 1, 0, 1};

        UniquePathsII solver = new UniquePathsII();
        for (int t = 0; t < grids.length; t++) {
            int memo = solver.uniquePathsWithObstaclesMemoization(grids[t]);
            int tab = solver.uniquePathsWithObstaclesTabulation(grids[t]);
            int opt = solver.uniquePathsWithObstacles(grids[t]);
            boolean ok = memo == expected[t] && tab == expected[t] && opt == expected[t];
            System.out.println((ok ? "PASS" : "FAIL") + " - " + Arrays.deepToString(grids[t]) + " (expected "
                    + expected[t] + ", memo " + memo + ", tab " + tab + ", opt " + opt + ")");
        }
    }
}
