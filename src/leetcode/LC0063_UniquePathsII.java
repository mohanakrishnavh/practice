package leetcode;

import java.util.Arrays;

/**
 * LeetCode Problem 63: Unique Paths II
 * Difficulty: Medium
 *
 * <p>You are given an {@code m x n} integer array {@code grid}. There is a robot initially
 * located at the top-left corner. The robot tries to move to the bottom-right corner, and can only
 * move either down or right at any point in time. An obstacle and space are marked as {@code 1}
 * and {@code 0} respectively in the grid. A path that the robot takes cannot include any square
 * that is an obstacle. Return the number of possible unique paths that the robot can take to reach
 * the bottom-right corner.
 *
 * <p>Example 1:
 * <pre>
 * Input: obstacleGrid = [[0,0,0],[0,1,0],[0,0,0]]
 * Output: 2
 * Explanation: There is one obstacle in the middle of the 3x3 grid above.
 * There are two ways to reach the bottom-right corner:
 * 1. Right -&gt; Right -&gt; Down -&gt; Down
 * 2. Down -&gt; Down -&gt; Right -&gt; Right
 * </pre>
 *
 * <p>Example 2:
 * <pre>
 * Input: obstacleGrid = [[0,1],[0,0]]
 * Output: 1
 * </pre>
 *
 * <p>Constraints: {@code 1 <= m, n <= 100}, and every cell is 0 or 1.
 *
 * <p><b>Idea:</b> a free cell is reached from the cell above or the cell to the left, so
 * {@code paths(i, j) = paths(i - 1, j) + paths(i, j - 1)}, with {@code paths(0, 0) = 1}. An
 * obstacle has 0 paths. Each row only needs the row above it, so two rows are enough.
 *
 * <p>Time complexity: O(m * n). Space complexity: O(n).
 *
 * @author Mohanakrishna, Vanamala Hariprasad
 * @version 1.0
 * @see dsa.dynamicprogramming.twodimentionalarray.UniquePathsII
 */
public class LC0063_UniquePathsII {

    /**
     * Counts the distinct right/down paths from the top-left to the bottom-right of a grid that
     * avoid every obstacle.
     *
     * <p>Space-optimized tabulation: {@code prev} holds the path counts for row {@code i - 1} and
     * {@code current} is filled for row {@code i} from left to right. An obstacle has 0 paths
     * (checked first, so a blocked start gives 0), the start cell has 1, and every other cell adds
     * {@code up = prev[j]} (0 in the first row) and {@code left = current[j - 1]} (0 in the first
     * column).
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
     * Test driver covering the LeetCode examples and edge cases.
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

        LC0063_UniquePathsII solver = new LC0063_UniquePathsII();
        for (int t = 0; t < grids.length; t++) {
            int result = solver.uniquePathsWithObstacles(grids[t]);
            System.out.println((result == expected[t] ? "PASS" : "FAIL") + " - " + Arrays.deepToString(grids[t])
                    + " (expected " + expected[t] + ", got " + result + ")");
        }
    }
}
