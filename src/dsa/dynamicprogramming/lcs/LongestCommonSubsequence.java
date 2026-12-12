package dsa.dynamicprogramming.lcs;

import java.util.Arrays;

/**
 * Longest Common Subsequence (LCS) Problem.
 * 
 * <p>Given two strings, find the length of the longest subsequence present in both of them.
 * A subsequence is a sequence that appears in the same relative order but not necessarily contiguous.
 *
 * <p>Recurrence, where {@code dp[i][j]} is the LCS length of the first i characters of
 * text1 and the first j characters of text2:
 * <ul>
 *   <li>Match ({@code text1[i-1] == text2[j-1]}): {@code dp[i][j] = 1 + dp[i-1][j-1]}</li>
 *   <li>No match: {@code dp[i][j] = max(dp[i-1][j], dp[i][j-1])} - skip a character from either string</li>
 *   <li>Base case: {@code dp[0][j] = dp[i][0] = 0} - an empty string has no common subsequence</li>
 * </ul>
 * Because a mismatch carries over the best value so far, the answer is {@code dp[m][n]}
 * (unlike Longest Common Substring, where a mismatch resets the length to 0).
 *
 * <p>This implementation provides four approaches with increasing optimization:
 * <ul>
 *   <li>Recursion - Explores all possibilities</li>
 *   <li>Memoization (Top-Down DP) - Caches overlapping subproblems</li>
 *   <li>Tabulation (Bottom-Up DP) - Iteratively fills DP table</li>
 *   <li>Space Optimization - Uses only two arrays instead of 2D table</li>
 * </ul>
 * 
 * <p>Example: For s1 = "abcde" and s2 = "ace", the LCS is "ace" with length 3.
 * 
 * @author Mohanakrishna, Vanamala Hariprasad
 * @version 1.0
 */
public class LongestCommonSubsequence {

    /**
     * Finds the length of LCS using plain recursion.
     *
     * <p>Starts from the last index of both strings and works backwards, exploring
     * every way of matching or skipping characters.
     *
     * <p>Time Complexity: O(2^(m+n)) - Each mismatch branches into two calls, and
     * overlapping subproblems are recomputed
     * <p>Space Complexity: O(m+n) - Maximum recursion depth
     *
     * @param text1 first string
     * @param text2 second string
     * @return length of longest common subsequence, or 0 if either string is null
     */
    public int longestCommonSubsequence(String text1, String text2) {
        if (text1 == null || text2 == null) {
            return 0;
        }

        int m = text1.length();
        int n = text2.length();

        return longestCommonSubsequence(m - 1, text1, n - 1, text2);
    }

    /**
     * Recursive helper that computes the LCS length of the prefixes
     * text1[0..idx1] and text2[0..idx2].
     *
     * <p>If the characters at idx1 and idx2 match, they extend the LCS by 1 and both
     * indices move back. Otherwise, the best of skipping a character from either
     * string is taken.
     *
     * @param idx1 current index in text1 (prefix end, inclusive)
     * @param text1 first string
     * @param idx2 current index in text2 (prefix end, inclusive)
     * @param text2 second string
     * @return LCS length of the two prefixes; 0 when either index is negative
     */
    private int longestCommonSubsequence(int idx1, String text1, int idx2, String text2) {
        if (idx1 < 0 || idx2 < 0) {
            return 0;
        }

        // Case 1: There is a match at the current index
        if (text1.charAt(idx1) == text2.charAt(idx2)) {
            return 1 + longestCommonSubsequence(idx1 - 1, text1, idx2 - 1, text2);
        }

        // Case 2: There is no match at the current index
        return Math.max(longestCommonSubsequence(idx1 - 1, text1, idx2, text2), longestCommonSubsequence(idx1, text1, idx2 - 1, text2));
    }

    /**
     * Finds the length of LCS using memoization (Top-Down DP).
     * 
     * <p>Caches results of subproblems to avoid redundant calculations.
     * 
     * <p>Time Complexity: O(m*n) - Each state computed once
     * <p>Space Complexity: O(m*n) - DP table, plus O(m+n) recursion stack
     * 
     * @param text1 first string
     * @param text2 second string
     * @return length of longest common subsequence
     */
    public static int lcs(String text1, String text2) {
        int n = text1.length();
        int m = text2.length();

        int[][] dp = new int[n + 1][m + 1];
        for (int i = 0; i <= n; i++) {
            Arrays.fill(dp[i], -1);
        }

        return lcs(n - 1, m - 1, text1, text2, dp);
    }

    /**
     * Helper method for memoized LCS calculation.
     * 
     * @param i current index in text1
     * @param j current index in text2
     * @param text1 first string
     * @param text2 second string
     * @param dp memoization table
     * @return LCS length from indices i and j
     */
    private static int lcs(int i, int j, String text1, String text2, int[][] dp) {
        if (i < 0 || j < 0) {
            return 0;
        }

        if (dp[i][j] != -1) {
            return dp[i][j];
        }

        if (text1.charAt(i) == text2.charAt(j)) {
            dp[i][j] = 1 + lcs(i - 1, j - 1, text1, text2, dp);
        } else {
            dp[i][j] = Math.max(lcs(i - 1, j, text1, text2, dp), lcs(i, j - 1, text1, text2, dp));
        }

        return dp[i][j];
    }

    /**
     * Finds the length of LCS using tabulation (Bottom-Up DP).
     * 
     * <p>Builds the DP table iteratively from base cases to final answer.
     * 
     * <p>Time Complexity: O(m*n) - Fills entire DP table
     * <p>Space Complexity: O(m*n) - DP table
     * 
     * @param text1 first string
     * @param text2 second string
     * @return length of longest common subsequence
     */
    public static int lcs2(String text1, String text2) {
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

        return dp[m][n];
    }

    /**
     * Finds the length of LCS with space optimization.
     * 
     * <p>Uses only two arrays (previous and current row) instead of full 2D table.
     * 
     * <p>Time Complexity: O(m*n) - Same as tabulation
     * <p>Space Complexity: O(min(m, n)) - Two rows sized by the shorter string
     * 
     * @param text1 first string
     * @param text2 second string
     * @return length of longest common subsequence
     */
    public static int lcs3(String text1, String text2) {
        // Make text1 the longer string so the rows (sized by text2) use the smaller length
        if (text1.length() < text2.length()) {
            String temp = text1;
            text1 = text2;
            text2 = temp;
        }

        int m = text1.length();
        int n = text2.length();

        int[] prev = new int[n + 1];
        for (int i = 1; i <= m; i++) {
            int[] current = new int[n + 1];
            for (int j = 1; j <= n; j++) {
                if (text1.charAt(i - 1) == text2.charAt(j - 1)) {
                    current[j] = 1 + prev[j - 1];
                } else {
                    current[j] = Math.max(prev[j], current[j - 1]);
                }
            }

            prev = current;
        }

        return prev[n];
    }

    /**
     * Runs every approach on sample inputs and checks each against the expected length.
     *
     * @param args command-line arguments (not used)
     */
    public static void main(String[] args) {
        String[][] inputs = {
                {"abcde", "ace"},          // "ace": the classic example
                {"abcd", "abzd"},          // "abd": skips the 'c' vs 'z' mismatch
                {"acd", "ced"},            // "cd"
                {"abc", "def"},            // no common characters
                {"abc", "abc"},            // identical strings
                {"abcdgh", "aedfhr"},      // "adh"
                {"aggtab", "gxtxayb"},     // "gtab"
                {"abcdef", "fedcba"},      // reversed: only 1 character keeps its order
                {"a", "a"},                // single matching character
                {"", "abc"},               // empty string
                {"aaaa", "aa"},            // repeated characters
                {"bl", "yby"},             // strings of different lengths
        };
        int[] expected = {3, 3, 2, 0, 3, 3, 4, 1, 1, 0, 2, 1};

        LongestCommonSubsequence solver = new LongestCommonSubsequence();
        for (int t = 0; t < inputs.length; t++) {
            String s1 = inputs[t][0], s2 = inputs[t][1];
            int rec = solver.longestCommonSubsequence(s1, s2);
            int memo = lcs(s1, s2);
            int tab = lcs2(s1, s2);
            int opt = lcs3(s1, s2);
            boolean ok = rec == expected[t] && memo == expected[t] && tab == expected[t] && opt == expected[t];
            System.out.println((ok ? "PASS" : "FAIL") + " - (\"" + s1 + "\", \"" + s2 + "\") (expected "
                    + expected[t] + ", rec " + rec + ", memo " + memo + ", tab " + tab + ", opt " + opt + ")");
        }

        // null input is treated as no common subsequence (only the recursive version checks for null)
        System.out.println((solver.longestCommonSubsequence(null, "abc") == 0 ? "PASS" : "FAIL")
                + " - (null, \"abc\") (expected 0)");
    }
}
