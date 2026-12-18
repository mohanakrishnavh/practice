package dsa.dynamicprogramming.lis;

import java.util.Arrays;

/**
 * Longest Increasing Subsequence (LIS) Problem.
 *
 * <p>Given an array of integers, find the length of the longest strictly increasing subsequence.
 * A subsequence is a sequence that can be derived from the array by deleting some or no elements
 * without changing the order of the remaining elements.
 *
 * <p>Recurrence, where {@code dp[index][prevIndex + 1]} is the LIS length obtainable from
 * {@code nums[index..]} when the last element chosen so far is {@code nums[prevIndex]}
 * ({@code prevIndex = -1} means nothing has been chosen yet):
 * <ul>
 *   <li>Skip: {@code dp[index][prevIndex+1] = dp[index+1][prevIndex+1]}</li>
 *   <li>Take (only if {@code prevIndex == -1} or {@code nums[index] > nums[prevIndex]}):
 *       {@code 1 + dp[index+1][index+1]}</li>
 *   <li>The answer is the better of the two; the base case is 0 when index reaches the end</li>
 * </ul>
 *
 * <p>This implementation provides five approaches with increasing optimization:
 * <ul>
 *   <li>Recursion - Explores all take / skip choices</li>
 *   <li>Memoization (Top-Down DP) - Caches overlapping subproblems</li>
 *   <li>Tabulation (Bottom-Up DP) - Iteratively fills the DP table</li>
 *   <li>Space Optimization - Keeps only the next row instead of the full 2D table</li>
 *   <li>1D "ending at i" DP - Alternate formulation; the basis for printing the LIS itself</li>
 * </ul>
 *
 * <p>Example: For [10, 9, 2, 5, 3, 7, 101, 18], the LIS is [2, 3, 7, 101] with length 4.
 *
 * <p>Note: all approaches here are O(n^2) or worse. An O(n log n) solution exists
 * (binary search over the smallest tail of each length) but is not implemented in this class.
 *
 * @author Mohanakrishna, Vanamala Hariprasad
 * @version 1.0
 */
public class LongestIncreasingSubsequence {

    /**
     * Finds the LIS length using plain recursion.
     *
     * <p>At every index there are two choices: skip the element, or take it when it is
     * larger than the previously taken element.
     *
     * <p>Time Complexity: O(2^n) - Two branches per element, overlapping subproblems recomputed
     * <p>Space Complexity: O(n) - Recursion stack
     *
     * @param nums input array
     * @return length of longest strictly increasing subsequence
     */
    public int longestIncreasingSubsequence(int[] nums) {
        return longestIncreasingSubsequence(nums, 0, -1);
    }

    /**
     * Recursive helper that computes the LIS length obtainable from nums[index..].
     *
     * @param nums input array
     * @param index current index
     * @param previousIndex index of the previously taken element, or -1 if none has been taken
     * @return LIS length from the current position
     */
    private int longestIncreasingSubsequence(int[] nums, int index, int previousIndex) {
        if (index == nums.length) {
            return 0;
        }

        // Skip the current element
        int length = longestIncreasingSubsequence(nums, index + 1, previousIndex);

        // Take the current element if it extends the increasing sequence
        if (previousIndex == -1 || nums[index] > nums[previousIndex]) {
            length = Math.max(length, 1 + longestIncreasingSubsequence(nums, index + 1, index));
        }

        return length;
    }

    /**
     * Finds the LIS length using memoization (Top-Down DP).
     *
     * <p>Same recursion as {@link #longestIncreasingSubsequence(int[])}, but each
     * (index, previousIndex) state is solved once and cached.
     *
     * <p>Time Complexity: O(n^2) - n*(n+1) states, each computed once in O(1)
     * <p>Space Complexity: O(n^2) - DP table, plus O(n) recursion stack
     *
     * @param nums input array
     * @return length of longest strictly increasing subsequence
     */
    public int longestIncreasingSubsequenceMemoized(int[] nums) {
        int n = nums.length;
        int[][] dp = new int[n][n + 1];
        for (int i = 0; i < n; i++) {
            Arrays.fill(dp[i], -1);
        }

        return longestIncreasingSubsequenceMemoized(nums, 0, -1, dp);
    }

    /**
     * Helper method for memoized LIS calculation.
     *
     * @param nums input array
     * @param index current index
     * @param previousIndex index of the previously taken element, or -1 if none has been taken
     * @param dp memoization table; dp[index][previousIndex + 1] is the cached result, -1 if not computed
     * @return LIS length from the current position
     */
    private int longestIncreasingSubsequenceMemoized(int[] nums, int index, int previousIndex, int[][] dp) {
        if (index == nums.length) {
            return 0;
        }

        // previousIndex is shifted by 1 so that -1 (nothing taken) maps to column 0
        if (dp[index][previousIndex + 1] != -1) {
            return dp[index][previousIndex + 1];
        }

        int length = longestIncreasingSubsequenceMemoized(nums, index + 1, previousIndex, dp);
        if (previousIndex == -1 || nums[index] > nums[previousIndex]) {
            length = Math.max(length, 1 + longestIncreasingSubsequenceMemoized(nums, index + 1, index, dp));
        }

        dp[index][previousIndex + 1] = length;

        return dp[index][previousIndex + 1];
    }

    /**
     * Finds the LIS length using tabulation (Bottom-Up DP).
     *
     * <p>Fills the table from the end of the array backwards, so every cell it reads
     * (row {@code index + 1}) is already computed.
     *
     * <p>Time Complexity: O(n^2) - Nested loops over index and previous index
     * <p>Space Complexity: O(n^2) - DP table of size (n+1) x (n+1)
     *
     * @param nums input array
     * @return length of longest strictly increasing subsequence
     */
    public int longestIncreasingSubsequenceBottomUp(int[] nums) {
        int n = nums.length;
        int[][] dp = new int[n + 1][n + 1];

        for (int index = n - 1; index >= 0; index--) {
            for (int prevIndex = index - 1; prevIndex >= -1; prevIndex--) {
                // Skip the current element
                int length = dp[index + 1][prevIndex + 1];

                // Take the current element if it extends the increasing sequence
                if (prevIndex == -1 || nums[index] > nums[prevIndex]) {
                    length = Math.max(length, 1 + dp[index + 1][index + 1]);
                }

                dp[index][prevIndex + 1] = length;
            }
        }

        return dp[0][0];
    }

    /**
     * Finds the LIS length with space optimization.
     *
     * <p>Row {@code index} of the table only depends on row {@code index + 1}, so only
     * the next row is kept instead of the full 2D table.
     *
     * <p>Time Complexity: O(n^2) - Same as tabulation
     * <p>Space Complexity: O(n) - Two rows of size n+1 (a new row is allocated per index,
     * but only two are alive at a time)
     *
     * @param nums input array
     * @return length of longest strictly increasing subsequence
     */
    public int longestIncreasingSubsequenceSpaceOptimized(int[] nums) {
        int n = nums.length;
        int[] next = new int[n + 1];

        for (int index = n - 1; index >= 0; index--) {
            int[] current = new int[n + 1];
            for (int prevIndex = index - 1; prevIndex >= -1; prevIndex--) {
                // Skip the current element
                int length = next[prevIndex + 1];

                // Take the current element if it extends the increasing sequence
                if (prevIndex == -1 || nums[index] > nums[prevIndex]) {
                    length = Math.max(length, 1 + next[index + 1]);
                }

                current[prevIndex + 1] = length;
            }

            next = current;
        }

        return next[0];
    }

    /**
     * Finds the LIS length using a 1D "longest sequence ending at i" table.
     *
     * <p>{@code dp[i]} is the length of the longest increasing subsequence that ends
     * exactly at {@code nums[i]}: every smaller earlier element {@code nums[prev]} can
     * be extended, giving {@code dp[i] = max(1 + dp[prev])}, and a single element is
     * a subsequence of length 1. The answer is the largest value in {@code dp}.
     *
     * <p>This is the alternate approach used to <em>print</em> the LIS: because each
     * {@code dp[i]} is tied to a concrete last element, storing the {@code prev} index that
     * produced the best value for each i (a parent array) lets the sequence be rebuilt by
     * walking back from the index with the maximum length. The take/skip tables above only
     * track the length, not which elements were chosen.
     *
     * <p>Time Complexity: O(n^2) - For each i, scan all earlier elements
     * <p>Space Complexity: O(n) - One dp array
     *
     * @param nums input array
     * @return length of longest strictly increasing subsequence; 0 for an empty array
     */
    public int longestIncreasingSubsequence1D(int[] nums) {
        int n = nums.length, maxLength = 1;
        int[] dp = new int[n];
        // Every element on its own is an increasing subsequence of length 1
        Arrays.fill(dp, 1);

        for (int i = 0; i < n; i++) {
            for (int prev = 0; prev < i; prev++) {
                // nums[i] can extend the best sequence ending at nums[prev]
                if (nums[prev] < nums[i]) {
                    dp[i] = Math.max(dp[i], 1 + dp[prev]);
                }
            }

            maxLength = Math.max(maxLength, dp[i]);
        }

        return maxLength;
    }

    /**
     * Runs every approach on sample inputs and checks each against the expected length.
     *
     * @param args command-line arguments (not used)
     */
    public static void main(String[] args) {
        int[][] inputs = {
                {10, 9, 2, 5, 3, 7, 101, 18},          // [2, 3, 7, 101]
                {0, 1, 0, 3, 2, 3},                    // [0, 1, 2, 3]
                {7, 7, 7, 7, 7, 7, 7},                 // strictly increasing: duplicates do not count
                {1, 2, 3, 4, 5},                       // already increasing: the whole array
                {5, 4, 3, 2, 1},                       // decreasing: any single element
                {},                                    // empty array
                {1},                                   // single element
                {-2, -1},                              // negative values
                {1, 3, 6, 7, 9, 4, 10, 5, 6},          // [1, 3, 6, 7, 9, 10]
                {4, 10, 4, 3, 8, 9},                   // [4, 8, 9]
                {3, 5, 6, 2, 5, 4, 19, 5, 6, 7, 12},   // [2, 4, 5, 6, 7, 12]
        };
        int[] expected = {4, 4, 1, 5, 1, 0, 1, 2, 6, 3, 6};

        LongestIncreasingSubsequence solver = new LongestIncreasingSubsequence();
        for (int t = 0; t < inputs.length; t++) {
            int[] nums = inputs[t];
            int rec = solver.longestIncreasingSubsequence(nums);
            int memo = solver.longestIncreasingSubsequenceMemoized(nums);
            int tab = solver.longestIncreasingSubsequenceBottomUp(nums);
            int opt = solver.longestIncreasingSubsequenceSpaceOptimized(nums);
            int oneD = solver.longestIncreasingSubsequence1D(nums);
            boolean ok = rec == expected[t] && memo == expected[t] && tab == expected[t]
                    && opt == expected[t] && oneD == expected[t];
            System.out.println((ok ? "PASS" : "FAIL") + " - " + Arrays.toString(nums) + " (expected "
                    + expected[t] + ", rec " + rec + ", memo " + memo + ", tab " + tab + ", opt " + opt + ", 1d " + oneD + ")");
        }
    }
}
