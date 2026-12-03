package leetcode;

import java.util.Stack;

/**
 * LeetCode Problem 402: Remove K Digits
 * Difficulty: Medium
 *
 * <p>Given string {@code num} representing a non-negative integer {@code num}, and an integer
 * {@code k}, return the smallest possible integer after removing {@code k} digits from
 * {@code num}.
 *
 * <p>Example 1:
 * <pre>
 * Input: num = "1432219", k = 3
 * Output: "1219"
 * Explanation: Remove the three digits 4, 3, and 2 to form the new number 1219 which is the smallest.
 * </pre>
 *
 * <p>Example 2:
 * <pre>
 * Input: num = "10200", k = 1
 * Output: "200"
 * Explanation: Remove the leading 1 and the number is 200. Note that the output must not contain
 * leading zeroes.
 * </pre>
 *
 * <p>Example 3:
 * <pre>
 * Input: num = "10", k = 2
 * Output: "0"
 * Explanation: Remove all the digits from the number and it is left with nothing which is 0.
 * </pre>
 *
 * <p>Constraints: {@code 1 <= k <= num.length <= 10^5}, {@code num} consists of only digits and
 * has no leading zeros except for the zero itself.
 *
 * <p><b>Idea:</b> greedy with a monotonic stack. Scan left to right and pop any kept digit that is
 * bigger than the current one while removals are left. Use up any remaining removals from the
 * end, then strip leading zeros.
 *
 * <p>Time complexity: O(n). Space complexity: O(n).
 *
 * @author Mohanakrishna, Vanamala Hariprasad
 * @version 1.0
 * @see dsa.stack.RemoveKDigits
 */
public class LC0402_RemoveKDigits {

    /**
     * Removes {@code k} digits from {@code num} to make the smallest possible number.
     *
     * <p>Builds a stack of kept digits in non-decreasing order, popping any digit bigger than the
     * one arriving while removals are left. Any removals still left take digits from the end.
     * The stack is then read out, leading zeros are removed, and an empty result becomes
     * {@code "0"}.
     *
     * <p>Time Complexity: O(n) - each digit is pushed and popped at most once
     * <p>Space Complexity: O(n) - stack and result builder
     *
     * @param num a non-negative integer as a string, with no leading zeros except "0" itself
     * @param k   number of digits to remove, {@code 0 <= k <= num.length()}
     * @return the smallest number left, without leading zeros, or {@code "0"} if nothing is left
     */
    public String removeKdigits(String num, int k) {
        Stack<Character> stack = new Stack<>();
        for (int i = 0; i < num.length(); i++) {
            // a bigger digit before a smaller one: removing it makes the number smaller
            while(!stack.isEmpty() && k > 0 && (stack.peek() - '0') > (num.charAt(i) - '0')) {
                stack.pop();
                k--;
            }

            stack.push(num.charAt(i));
        }

        // removals left: the stack is non-decreasing, so remove the largest digits from the end
        while (k > 0) {
            stack.pop();
            k--;
        }

        // popping the stack gives the digits in reverse order
        StringBuilder result = new StringBuilder();
        while (!stack.isEmpty()) {
            result.append(stack.pop());
        }

        // Remove all the leading '0's from the front
        // (they are at the end of the reversed builder, so deleting them there is O(1) each)
        while(!result.isEmpty() && result.charAt(result.length() - 1) == '0') {
            result.deleteCharAt(result.length() - 1);
        }

        // every digit was removed, or only zeros were left
        if (result.isEmpty()) {
            return "0";
        }

        // put the digits back in their original order
        return result.reverse().toString();
    }

    /**
     * Test driver covering the LeetCode examples and edge cases.
     *
     * @param args unused command-line arguments
     */
    public static void main(String[] args) {
        String[] nums = {
                "1432219", // Example 1: remove 4, 3 and 2
                "10200",   // Example 2: remove the 1, then the leading zeros
                "10",      // Example 3: remove everything
                "1234",    // k = 0: unchanged
                "12345",   // already increasing: remove from the end
                "54321",   // decreasing: remove from the front
                "1111",    // equal digits are not popped: remove from the end
                "112",     // remove the 2 at the end, not a 1
                "9",       // a single digit removed
                "100200",  // leading zeros in the middle of the result
                "10001",   // only zeros left after the removals
        };
        int[] ks = {3, 1, 2, 0, 2, 2, 2, 1, 1, 1, 4};
        String[] expected = {"1219", "200", "0", "1234", "123", "321", "11", "11", "0", "200", "0"};

        LC0402_RemoveKDigits solver = new LC0402_RemoveKDigits();
        for (int t = 0; t < nums.length; t++) {
            String result = solver.removeKdigits(nums[t], ks[t]);
            System.out.println((result.equals(expected[t]) ? "PASS" : "FAIL") + " - num=\"" + nums[t] + "\", k="
                    + ks[t] + " (expected \"" + expected[t] + "\", got \"" + result + "\")");
        }
    }
}
