package leetcode;

/**
 * LeetCode Problem 62: Unique Paths
 * Difficulty: Medium
 *
 * <p>There is a robot on an {@code m x n} grid. The robot is initially located at the top-left
 * corner and tries to move to the bottom-right corner. The robot can only move either down or right
 * at any point in time. Given the two integers {@code m} and {@code n}, return the number of
 * possible unique paths that the robot can take to reach the bottom-right corner.
 *
 * <p>Example 1:
 * <pre>
 * Input: m = 3, n = 7
 * Output: 28
 * </pre>
 *
 * <p>Example 2:
 * <pre>
 * Input: m = 3, n = 2
 * Output: 3
 * Explanation: From the top-left corner, there are a total of 3 ways to reach the bottom-right corner:
 * 1. Right -&gt; Down -&gt; Down
 * 2. Down -&gt; Down -&gt; Right
 * 3. Down -&gt; Right -&gt; Down
 * </pre>
 *
 * <p><b>Idea:</b> a cell is reached from the cell above or the cell to the left, so
 * {@code paths(i, j) = paths(i - 1, j) + paths(i, j - 1)}, with {@code paths(0, 0) = 1}. Each
 * row only needs the row above it, so two rows are enough.
 *
 * <p>Time complexity: O(m * n). Space complexity: O(n).
 *
 * @author Mohanakrishna, Vanamala Hariprasad
 * @version 1.0
 * @see dsa.dynamicprogramming.twodimentionalarray.UniquePaths
 */
public class LC0062_UniquePaths {

    /**
     * Counts the distinct right/down paths from the top-left to the bottom-right of an
     * {@code m x n} grid.
     *
     * <p>Space-optimized tabulation: {@code prev} holds the path counts for row {@code i - 1} and
     * {@code current} is filled for row {@code i} from left to right. The start cell has 1 path;
     * every other cell adds {@code up = prev[j]} (0 in the first row) and
     * {@code left = current[j - 1]} (0 in the first column).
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
     * Test driver covering the LeetCode examples and edge cases.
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

        LC0062_UniquePaths solver = new LC0062_UniquePaths();
        for (int t = 0; t < grids.length; t++) {
            int m = grids[t][0], n = grids[t][1];
            int result = solver.uniquePaths(m, n);
            System.out.println((result == expected[t] ? "PASS" : "FAIL") + " - m=" + m + ", n=" + n
                    + " (expected " + expected[t] + ", got " + result + ")");
        }
    }
}
