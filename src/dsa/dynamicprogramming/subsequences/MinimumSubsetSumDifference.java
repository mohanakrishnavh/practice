package dsa.dynamicprogramming.subsequences;

import java.util.Arrays;

/**
 * Minimum Subset Sum Difference Problem.
 * 
 * <p>Given an array of integers, partition it into two subsets such that
 * the absolute difference between their sums is minimized.
 * 
 * <p>Approach:
 * - Find all possible subset sums up to totalSum/2 using DP
 * - The largest achievable sum ≤ totalSum/2 is S1
 * - The other subset sum S2 = totalSum - S1
 * - Minimum difference = |S1 - S2| = |S1 - (totalSum - S1)| = |2*S1 - totalSum|
 * 
 * <p>Time Complexity: O(n * sum/2) where sum is total array sum
 * <p>Space Complexity: O(sum/2) - Space-optimized DP
 * 
 * <p>Example: For [1, 6, 11, 5], minimum difference = 1 (partition: [11] and [1,6,5])
 * 
 * @author Mohanakrishna, Vanamala Hariprasad
 * @version 1.0
 */
public class MinimumSubsetSumDifference {
    /**
     * Finds the minimum absolute difference between two subset sums.
     * 
     * <p>Uses space-optimized DP to find all achievable sums up to totalSum/2.
     * 
     * <p>Time Complexity: O(n * sum/2)
     * <p>Space Complexity: O(sum/2)
     * 
     * @param arr input array
     * @return minimum absolute difference between two subset sums
     */
    public int minDifference(int[] arr) {
        int k = 0;
        for (int j : arr) {
            k += j;
        }

        boolean[] subsetSums = hasSubsetSum(arr, k);
        int minDiff = Integer.MAX_VALUE;
        for (int i = 0; i <= k/2; i++) {
            if (subsetSums[i]) {
                int sum2 = Math.abs(k - i);
                minDiff = Math.min(minDiff, Math.abs(sum2 - i));
            }
        }

        return minDiff == Integer.MAX_VALUE ? 0 : minDiff;
    }

    public static boolean[] hasSubsetSum(int[] arr, int k) {
        boolean[] previous = new boolean[k + 1];
        previous[0] = true;

        if (arr[0] <= k) {
            previous[arr[0]] = true;
        }

        for (int index = 1; index < arr.length; index++) {
            boolean[] current = new boolean[k + 1];
            current[0] = true;

            for (int target = 1; target <= k; target++) {
                boolean notTake = previous[target];
                boolean take = false;
                if (arr[index] <= target) {
                    take = previous[target - arr[index]];
                }

                current[target] = take || notTake;
            }

            previous = current;
        }

        return previous;
    }
}
