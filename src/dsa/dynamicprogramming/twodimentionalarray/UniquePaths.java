package dsa.dynamicprogramming.twodimentionalarray;

import java.util.Arrays;

/**
 * Unique Paths Problem (LeetCode 62).
 *
 * <p>A robot starts in the top-left cell of an {@code m x n} grid and wants to reach the
 * bottom-right cell. It can only move right or down. Count the number of distinct paths.
 *
 * <p><b>Idea:</b> the last move into cell {@code (i, j)} comes either from the cell above,
 * {@code (i - 1, j)}, or from the cell to the left, {@code (i, j - 1)}. So
 * {@code paths(i, j) = paths(i - 1, j) + paths(i, j - 1)}, with {@code paths(0, 0) = 1}; a
 * neighbour outside the grid contributes 0. Every cell in the first row or first column therefore
 * has exactly one path. The answer is {@code paths(m - 1, n - 1)}.
 *
 * <p>This implementation provides three approaches:
 * <ul>
 *   <li>Recursion with Memoization - O(m * n) time, O(m * n) space</li>
 *   <li>Tabulation - O(m * n) time, O(m * n) space</li>
 *   <li>Space Optimization - O(m * n) time, O(n) space</li>
 * </ul>
 *
 * <p>Example: for m = 3, n = 2 there are 3 paths: Right -&gt; Down -&gt; Down,
 * Down -&gt; Down -&gt; Right and Down -&gt; Right -&gt; Down.
 *
 * @author Mohanakrishna, Vanamala Hariprasad
 * @version 1.0
 * @see leetcode.LC0062_UniquePaths
 */
public class UniquePaths {

    /**
     * Counts the unique paths using recursion with memoization (top-down DP).
     *
     * <p>Starts the recursion at the bottom-right cell and works back towards the start, caching
     * each cell's answer in {@code dp} (-1 means not computed yet).
     *
     * <p>Time Complexity: O(m * n) - each cell is computed once
     * <p>Space Complexity: O(m * n) - DP table, plus O(m + n) recursion stack
     *
     * @param m number of rows (at least 1)
     * @param n number of columns (at least 1)
     * @return number of unique paths from {@code (0, 0)} to {@code (m - 1, n - 1)}
     */
    public int uniquePathsMemoization(int m, int n) {
        int[][] dp = new int[m][n];
        for (int[] row : dp) {
            Arrays.fill(row, -1);
        }

        return countPaths(m - 1, n - 1, dp);
    }

    /**
     * Recursive helper: number of paths from {@code (0, 0)} to cell {@code (i, j)}.
     *
     * <p>Base cases: a cell outside the grid ({@code i < 0} or {@code j < 0}) has 0 paths, and the
     * start cell has 1. Otherwise adds the paths into the cell above and the cell to the left, and
     * stores the sum in {@code dp[i][j]}.
     *
     * @param i  row index
     * @param j  column index
     * @param dp memoization table; {@code dp[i][j] == -1} means cell {@code (i, j)} is not computed yet
     * @return number of paths from {@code (0, 0)} to {@code (i, j)}
     */
    private int countPaths(int i, int j, int[][] dp) {
        if (i < 0 || j < 0) {
            return 0;
        }

        if (i == 0 && j == 0) {
            return 1;
        }

        if (dp[i][j] != -1) {
            return dp[i][j];
        }

        int up = countPaths(i - 1, j, dp);
        int left = countPaths(i, j - 1, dp);

        dp[i][j] = up + left;
        return dp[i][j];
    }

    /**
     * Counts the unique paths using tabulation (bottom-up DP).
     *
     * <p>Fills {@code dp} row by row from the top-left, where {@code dp[i][j]} is the number of
     * paths to cell {@code (i, j)}. The start cell is 1; every other cell adds the cell above
     * (0 in the first row) and the cell to the left (0 in the first column).
     *
     * <p>Time Complexity: O(m * n) - each cell is computed once
     * <p>Space Complexity: O(m * n) - DP table
     *
     * @param m number of rows (at least 1)
     * @param n number of columns (at least 1)
     * @return number of unique paths from {@code (0, 0)} to {@code (m - 1, n - 1)}
     */
    public int uniquePathsTabulation(int m, int n) {
        int[][] dp = new int[m][n];
        for (int i = 0; i < m; i++) {
            for (int j = 0; j < n; j++) {
                if (i == 0 && j == 0) {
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
     * Counts the unique paths using the space-optimized approach.
     *
     * <p>Same recurrence as {@link #uniquePathsTabulation(int, int)}, but only keeps two rows
     * instead of the whole table: {@code prev} holds the path counts for row {@code i - 1} and
     * {@code current} is filled for row {@code i} from left to right. For each cell:
     * <ul>
     *   <li>the start cell {@code (0, 0)} has 1 path;</li>
     *   <li>otherwise {@code up} is {@code prev[j]} (0 in the first row) and {@code left} is
     *       {@code current[j - 1]} (0 in the first column), and the cell's count is their sum.</li>
     * </ul>
     * After the last row, {@code prev[n - 1]} is the count for the bottom-right cell.
     *
     * <p>Time Complexity: O(m * n) - each cell is computed once
     * <p>Space Complexity: O(n) - two rows of length n
     *
     * @param m number of rows (at least 1)
     * @param n number of columns (at least 1)
     * @return number of unique paths from {@code (0, 0)} to {@code (m - 1, n - 1)}
     */
    public int uniquePaths(int m, int n) {
        int[] prev = new int[n];
        for (int i = 0; i < m; i++) {
            int[] current = new int[n];
            for (int j = 0; j < n; j++) {
                if (i == 0 && j == 0) {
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
        int[][] grids = {
                {3, 7},    // Example 1
                {3, 2},    // Example 2: R-D-D, D-D-R, D-R-D
                {7, 3},    // same as Example 1 with rows and columns swapped
                {1, 1},    // start is the end: one (empty) path
                {1, 5},    // a single row: only moves right
                {5, 1},    // a single column: only moves down
                {2, 2},    // R-D or D-R
                {3, 3},
                {10, 10},
                {23, 12},  // a large grid whose answer still fits in an int
        };
        int[] expected = {28, 3, 28, 1, 1, 1, 2, 6, 48620, 193536720};

        UniquePaths solver = new UniquePaths();
        for (int t = 0; t < grids.length; t++) {
            int m = grids[t][0], n = grids[t][1];
            int memo = solver.uniquePathsMemoization(m, n);
            int tab = solver.uniquePathsTabulation(m, n);
            int opt = solver.uniquePaths(m, n);
            boolean ok = memo == expected[t] && tab == expected[t] && opt == expected[t];
            System.out.println((ok ? "PASS" : "FAIL") + " - m=" + m + ", n=" + n + " (expected " + expected[t]
                    + ", memo " + memo + ", tab " + tab + ", opt " + opt + ")");
        }
    }
}
