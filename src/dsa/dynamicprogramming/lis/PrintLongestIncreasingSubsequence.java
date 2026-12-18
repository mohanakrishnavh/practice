package dsa.dynamicprogramming.lis;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Print Longest Increasing Subsequence (LIS) Problem.
 *
 * <p>Given an array of integers, return one longest strictly increasing subsequence
 * (the actual elements, not just its length). A subsequence keeps the relative order of
 * elements but need not be contiguous.
 *
 * <p>Approach: the 1D "longest sequence ending at i" DP plus a parent array.
 * <ul>
 *   <li>{@code dp[i]} is the length of the longest increasing subsequence that ends exactly
 *       at {@code nums[i]}. Every element alone has length 1; any earlier smaller element
 *       {@code nums[prev]} can be extended, so {@code dp[i] = max(1 + dp[prev])}.</li>
 *   <li>{@code hash[i]} (the parent array) remembers which {@code prev} gave that best value,
 *       or {@code i} itself if nothing improved on length 1 (it marks the start of a chain).</li>
 *   <li>The LIS ends at the index with the largest {@code dp} value. Starting there and
 *       following {@code hash} links backwards visits the elements in reverse order, which
 *       are then reversed.</li>
 * </ul>
 *
 * <p>Example: For [10, 9, 2, 5, 3, 7, 101, 18], dp = [1, 1, 1, 2, 2, 3, 4, 4]. The first
 * index reaching 4 is index 6 (value 101); its parent chain is 101 -> 7 -> 5 -> 2, so
 * the result is [2, 5, 7, 101].
 *
 * <p>When several LIS exist, only one is returned. Because the "best so far" is only
 * replaced on a strictly larger length, the one that ends at the earliest index wins.
 *
 * @author Mohanakrishna, Vanamala Hariprasad
 * @version 1.0
 * @see LongestIncreasingSubsequence
 */
public class PrintLongestIncreasingSubsequence {

    /**
     * Returns one longest strictly increasing subsequence of the array.
     *
     * <p>Step 1 fills {@code dp} and {@code hash}, tracking the index where the longest
     * sequence ends. Step 2 follows the {@code hash} links back from that index, collecting
     * elements in reverse order, then reverses the list.
     *
     * <p>Time Complexity: O(n^2) - For each i, scan all earlier elements; the backtrack adds O(n)
     * <p>Space Complexity: O(n) - dp and hash arrays (plus O(LIS length) for the result)
     *
     * @param nums input array
     * @return one longest strictly increasing subsequence; an empty list for an empty array
     */
    public List<Integer> getLIS(int[] nums) {
        int n = nums.length, maxLength = 1;
        if (n == 0) {
            return new ArrayList<>();
        }

        int[] dp = new int[n];
        int[] hash = new int[n];
        // Every element on its own is an increasing subsequence of length 1
        Arrays.fill(dp, 1);

        // Index where the longest sequence found so far ends
        int lastIndex = 0;

        for (int i = 0; i < n; i++) {
            // By default nums[i] starts its own chain, so its parent is itself
            hash[i] = i;
            for (int prev = 0; prev < i; prev++) {
                // nums[i] can extend the best sequence ending at nums[prev]
                if (nums[prev] < nums[i] && 1 + dp[prev] > dp[i]) {
                    dp[i] = 1 + dp[prev];
                    hash[i] = prev;
                }
            }

            if (dp[i] > maxLength) {
                maxLength = dp[i];
                lastIndex = i;
            }
        }

        // Backtrack: follow parent links until an element that is its own parent (chain start)
        List<Integer> lis = new ArrayList<>();
        lis.add(nums[lastIndex]);
        while (hash[lastIndex] != lastIndex) {
            lastIndex = hash[lastIndex];
            lis.add(nums[lastIndex]);
        }

        // Elements were collected from last to first
        Collections.reverse(lis);

        return lis;
    }

    /**
     * Checks that {@code lis} is strictly increasing and is a subsequence of {@code nums}
     * (test helper).
     *
     * <p>Time Complexity: O(n + k) - Single pass over nums with a pointer into lis
     * <p>Space Complexity: O(1)
     *
     * @param lis candidate subsequence
     * @param nums original array
     * @return true if lis is strictly increasing and appears in nums in the same order
     */
    private static boolean isIncreasingSubsequence(List<Integer> lis, int[] nums) {
        for (int i = 1; i < lis.size(); i++) {
            if (lis.get(i - 1) >= lis.get(i)) {
                return false;
            }
        }

        int k = 0;
        for (int i = 0; i < nums.length && k < lis.size(); i++) {
            if (nums[i] == lis.get(k)) {
                k++;
            }
        }

        return k == lis.size();
    }

    /**
     * Runs the solution on sample inputs. An LIS is not unique, so each result is checked by
     * its length and by being a strictly increasing subsequence of the input.
     *
     * @param args command-line arguments (not used)
     */
    public static void main(String[] args) {
        int[][] inputs = {
                {10, 9, 2, 5, 3, 7, 101, 18},          // length 4, e.g. [2, 5, 7, 101]
                {0, 1, 0, 3, 2, 3},                    // length 4, [0, 1, 2, 3]
                {7, 7, 7, 7, 7, 7, 7},                 // strictly increasing: duplicates do not count
                {1, 2, 3, 4, 5},                       // already increasing: the whole array
                {5, 4, 3, 2, 1},                       // decreasing: any single element
                {},                                    // empty array
                {1},                                   // single element
                {-2, -1},                              // negative values
                {1, 3, 6, 7, 9, 4, 10, 5, 6},          // length 6, [1, 3, 6, 7, 9, 10]
                {4, 10, 4, 3, 8, 9},                   // length 3, [4, 8, 9]
                {3, 5, 6, 2, 5, 4, 19, 5, 6, 7, 12},   // length 6, e.g. [3, 4, 5, 6, 7, 12]
        };
        int[] expectedLength = {4, 4, 1, 5, 1, 0, 1, 2, 6, 3, 6};

        PrintLongestIncreasingSubsequence solver = new PrintLongestIncreasingSubsequence();
        for (int t = 0; t < inputs.length; t++) {
            List<Integer> lis = solver.getLIS(inputs[t]);
            boolean ok = lis.size() == expectedLength[t] && isIncreasingSubsequence(lis, inputs[t]);
            System.out.println((ok ? "PASS" : "FAIL") + " - " + Arrays.toString(inputs[t]) + " (expected length "
                    + expectedLength[t] + ", got " + lis + ")");
        }
    }
}
