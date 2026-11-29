package dsa.array.slidingwindow.variablewindow;

import java.util.HashMap;
import java.util.Map;

/**
 * LargestSubarrayOfSumK
 * 
 * Finds the length of the longest subarray whose elements sum to {@code k}.
 *
 * <p>Two approaches are provided: a sliding window ({@link #maxSubArrayLen2}), valid only when all
 * values are non-negative, and a prefix-sum hash map ({@link #maxSubArrayLen}) that also works with
 * negative values and zeros.
 *
 * @author Mohanakrishna, Vanamala Hariprasad
 * @version 1.0
 */
public class LargestSubarrayOfSumK {

    /**
     * Finds the longest subarray with sum {@code k} using a variable-size sliding window.
     *
     * <p>Only valid for non-negative values: with no negatives, adding an element never lowers the
     * sum, so shrinking from the left is the only way to bring an oversized sum back down. For
     * arrays with negatives use {@link #maxSubArrayLen}.
     *
     * <p>Time complexity: O(n). Space complexity: O(1).
     *
     * @param nums array of non-negative integers
     * @param k    target sum
     * @return length of the longest subarray summing to {@code k}, or 0 if none exists
     */
    public static int maxSubArrayLen2(int[] nums, int k) {
        int sum = 0, maxLength = 0;
        // Window is [i, j]
        int i = 0, j = 0;

        while (j < nums.length) {
            // Expand: take in the element at j
            sum += nums[j];

            // Shrink from the left while the sum is too big; i <= j stops an empty window going negative
            while (sum > k && i <= j) {
                sum -= nums[i];
                i++;
            }

            // Check after shrinking: the window may now sum to exactly k
            if (sum == k) {
                maxLength = Math.max(maxLength, j - i + 1);
            }

            j++;
        }

        return maxLength;
    }

    /**
     * Finds the longest subarray with sum {@code k} using prefix sums.
     *
     * <p>For a running sum {@code s}, a subarray ending here sums to {@code k} if {@code s - k} was
     * seen earlier. Only the first index of each prefix sum is stored so the window is as long as possible.
     *
     * <p>Time complexity: O(n). Space complexity: O(n).
     *
     * @param nums input array (may contain negatives and zeros)
     * @param k    target sum
     * @return length of the longest subarray summing to {@code k}, or 0 if none exists
     */
    public static int maxSubArrayLen(int[] nums, int k) {
        Map<Integer, Integer> prefixMap = new HashMap<>();
        prefixMap.put(0, -1);
        int maxLength = 0, sum = 0;

        for (int i = 0; i < nums.length; i++) {
            sum += nums[i];

            int delta = sum - k;
            if (prefixMap.containsKey(delta)) {
                maxLength = Math.max(maxLength, i - prefixMap.get(delta));
            }

            // To maximize the window size we know to only store the index of the sum
            // first time it is encountered
            if (!prefixMap.containsKey(sum)) {
                prefixMap.put(sum, i);
            }
        }

        return maxLength;
    }

    /**
     * Runs one test case and prints PASS or FAIL.
     *
     * <p>{@link #maxSubArrayLen} is always checked. {@link #maxSubArrayLen2} is checked too when
     * {@code nonNegative} is true, since the sliding window does not support negative values.
     *
     * @param name        a short description of the case
     * @param nums        the input array
     * @param k           the target sum
     * @param expected    the expected longest length
     * @param nonNegative whether the sliding-window method should be tested as well
     */
    private static void check(String name, int[] nums, int k, int expected, boolean nonNegative) {
        int prefix = maxSubArrayLen(nums, k);
        boolean ok = prefix == expected;
        String detail = "prefix=" + prefix;

        if (nonNegative) {
            int window = maxSubArrayLen2(nums, k);
            ok = ok && window == expected;
            detail += ", window=" + window;
        }

        System.out.println((ok ? "PASS" : "FAIL")
                + " - " + name + " (expected " + expected + ", " + detail + ")");
    }

    /**
     * Test driver covering typical and edge cases.
     *
     * @param args unused command-line arguments
     */
    public static void main(String[] args) {
        // Non-negative inputs: both approaches must agree
        // Sum-5 subarrays: [4,1] (2), [1,1,1,2] (4), [2,3] (2), [5] (1) -> longest is 4
        check("positives [4 1 1 1 2 3 5]", new int[]{4, 1, 1, 1, 2, 3, 5}, 5, 4, true);
        // Zeros extend the window: the first prefix sum 2 is kept, giving [0,0,3]
        check("zeros extend the window", new int[]{2, 0, 0, 3}, 3, 3, true);
        // Best match [3,1,1] comes before the 5; adding 5 overshoots and no later window sums to 5
        check("window shrinks past an oversized element", new int[]{3, 1, 1, 5}, 5, 3, true);
        // Window must shrink from the left to reach k: 1+2+3 = 6 > 5, drop 1 -> [2,3]
        check("match found after shrinking", new int[]{1, 2, 3}, 5, 2, true);
        check("whole array sums to k", new int[]{1, 2, 3}, 6, 3, true);
        check("single element equals k", new int[]{5}, 5, 1, true);
        check("single element differs from k", new int[]{4}, 5, 0, true);
        // An element larger than k empties the window
        check("element larger than k", new int[]{1, 10, 2, 3}, 5, 2, true);
        check("no subarray sums to k", new int[]{1, 2, 3}, 100, 0, true);
        check("k = 0 with all zeros", new int[]{0, 0, 0}, 0, 3, true);
        check("k = 0 with positives", new int[]{1, 2}, 0, 0, true);
        check("empty array", new int[]{}, 5, 0, true);

        // Negatives: only the prefix-sum approach is valid
        check("negatives", new int[]{1, -1, 5, -2, 3}, 3, 4, false);
        check("negatives at the start", new int[]{-2, -1, 2, 1}, 1, 2, false);
        check("k = 0 cancelling pair", new int[]{1, -1}, 0, 2, false);
    }
}
