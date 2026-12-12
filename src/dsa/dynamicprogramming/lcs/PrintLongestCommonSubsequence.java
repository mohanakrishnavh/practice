package dsa.dynamicprogramming.lcs;

/**
 * Print Longest Common Subsequence (LCS) Problem.
 *
 * <p>Given two strings, return one longest subsequence present in both of them
 * (the actual string, not just its length). A subsequence keeps the relative order
 * of characters but need not be contiguous.
 *
 * <p>Approach: build the standard bottom-up LCS table, then backtrack from
 * {@code dp[m][n]} to {@code dp[0][0]} to reconstruct the characters:
 * <ul>
 *   <li>If the characters match, they belong to the LCS: record it and move diagonally.</li>
 *   <li>Otherwise, move towards the neighbour (up or left) holding the larger value,
 *       since that is where the current LCS length came from.</li>
 * </ul>
 *
 * <p>Example: For s1 = "abcde" and s2 = "bdgek", the LCS is "bde".
 *
 * <p>When several LCS strings exist, only one of them is returned; which one depends
 * on the tie-break when moving up vs. left.
 *
 * @author Mohanakrishna, Vanamala Hariprasad
 * @version 1.0
 */
public class PrintLongestCommonSubsequence {

    /**
     * Returns one longest common subsequence of the two strings.
     *
     * <p>Step 1 fills the tabulation table, where {@code dp[i][j]} is the LCS length of
     * the prefixes text1[0..i-1] and text2[0..j-1]. Step 2 walks back from
     * {@code dp[m][n]}, filling the result from the end since the walk visits
     * characters in reverse order.
     *
     * <p>Time Complexity: O(m*n) - Filling the DP table; the backtrack adds only O(m+n)
     * <p>Space Complexity: O(m*n) - DP table (plus O(LCS length) for the result)
     *
     * @param text1 first string
     * @param text2 second string
     * @return one longest common subsequence; empty string if there is none
     */
    public static String printLongestCommonSubsequence(String text1, String text2) {
        int m = text1.length();
        int n = text2.length();

        int[][] dp = new int[m + 1][n + 1];

        for (int i = 1; i <= m; i++) {
            for (int j = 1; j <= n; j++) {
                if (text1.charAt(i - 1) == text2.charAt(j - 1)) {
                    dp[i][j] = 1 + dp[i - 1][j - 1];
                } else {
                    dp[i][j] = Math.max(dp[i - 1][j], dp[i][j - 1]);
                }
            }
        }

        // Pre-size the result with placeholders so it can be filled from the end
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < dp[m][n]; i++) {
            sb.append('#');
        }

        // Backtrack from the bottom-right cell to reconstruct the LCS
        int i = m, j = n;
        int idx = dp[m][n] - 1;
        while (i > 0 && j > 0) {
            if (text1.charAt(i - 1) == text2.charAt(j - 1)) {
                // Match: this character is part of the LCS, move diagonally
                sb.setCharAt(idx--, text1.charAt(i - 1));
                i--;
                j--;
            } else if (dp[i - 1][j] > dp[i][j - 1]) {
                // No match: follow the larger neighbour (up here, left otherwise)
                i--;
            } else {
                j--;
            }
        }

        return sb.toString();
    }

    /**
     * Demonstrates printing the LCS on sample inputs.
     *
     * @param args command-line arguments (not used)
     */
    public static void main(String[] args) {
        System.out.println(printLongestCommonSubsequence("abcde", "bdgek"));
        System.out.println(printLongestCommonSubsequence("abcde", "ace"));
        System.out.println(printLongestCommonSubsequence("acd", "ced"));
    }
}
