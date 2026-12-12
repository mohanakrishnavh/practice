package dsa.dynamicprogramming.lcs;

import java.util.Arrays;

/**
 * Longest Common Substring Problem.
 *
 * <p>Given two strings, find the length of the longest substring present in both of them.
 * Unlike a subsequence, a substring must be contiguous.
 *
 * <p>Key difference from LCS: when characters do not match, the running length resets
 * to 0 instead of carrying over {@code max(up, left)}. So {@code dp[i][j]} is the length
 * of the common substring that <em>ends</em> at text1[i] and text2[j], and the answer is
 * the maximum over all cells, not the bottom-right cell.
 *
 * <p>This implementation provides four approaches with increasing optimization:
 * <ul>
 *   <li>Recursion - Explores all pairs of ending indices</li>
 *   <li>Memoization (Top-Down DP) - Caches overlapping subproblems</li>
 *   <li>Tabulation (Bottom-Up DP) - Iteratively fills DP table</li>
 *   <li>Space Optimization - Uses only two rows instead of 2D table</li>
 * </ul>
 *
 * <p>Example: For s1 = "abcd" and s2 = "abzd", the longest common substring is "ab"
 * with length 2.
 *
 * @author Mohanakrishna, Vanamala Hariprasad
 * @version 1.0
 */
public class LongestCommonSubstring {

    /**
     * Finds the length of the longest common substring using plain recursion.
     *
     * <p>Visits every pair of ending indices; for each pair, computes the length of
     * the matching run ending there and tracks the overall maximum.
     *
     * <p>Time Complexity: O(3^(m+n)) - Each call can branch into up to three calls, and
     * overlapping subproblems are recomputed
     * <p>Space Complexity: O(m+n) - Maximum recursion depth
     *
     * @param text1 first string
     * @param text2 second string
     * @return length of longest common substring, or 0 if either string is null
     */
    public int longestCommonSubstring(String text1, String text2) {
        if (text1 == null || text2 == null) {
            return 0;
        }

        int m = text1.length(), n = text2.length();
        int[] maxLength = new int[1];

        longestCommonSubstring(m - 1, text1, n - 1, text2, maxLength);

        return maxLength[0];
    }

    /**
     * Recursive helper that returns the length of the common substring ending at
     * text1[idx1] and text2[idx2], while exploring all smaller index pairs.
     *
     * <p>If the characters match, the run extends the one ending at (idx1-1, idx2-1);
     * otherwise the run length is 0. The two extra calls (moving idx1 or idx2 back)
     * make sure every ending pair is visited so the maximum can be found.
     *
     * @param idx1 current index in text1
     * @param text1 first string
     * @param idx2 current index in text2
     * @param text2 second string
     * @param maxLength single-element holder for the best length seen so far
     * @return length of the common substring ending at idx1 and idx2; 0 if either index is negative
     */
    private int longestCommonSubstring(int idx1, String text1, int idx2, String text2, int[] maxLength) {
        if (idx1 < 0 || idx2 < 0) {
            return 0;
        }

        int length = 0;
        if (text1.charAt(idx1) == text2.charAt(idx2)) {
            length = 1 +  longestCommonSubstring(idx1 - 1, text1, idx2 - 1, text2, maxLength);
            maxLength[0] = Math.max(length, maxLength[0]);
        }

        longestCommonSubstring(idx1 - 1, text1, idx2, text2, maxLength);
        longestCommonSubstring(idx1, text1, idx2 - 1, text2, maxLength);

        return length;
    }

    /**
     * Finds the length of the longest common substring using memoization (Top-Down DP).
     *
     * <p>Same recursion as {@link #longestCommonSubstring(String, String)}, but each
     * (idx1, idx2) pair is solved once and cached.
     *
     * <p>Time Complexity: O(m*n) - Each state computed once
     * <p>Space Complexity: O(m*n) - DP table, plus O(m+n) recursion stack
     *
     * @param text1 first string
     * @param text2 second string
     * @return length of longest common substring, or 0 if either string is null
     */
    public int longestCommonSubstringMemoized(String text1, String text2) {
        if (text1 == null || text2 == null) {
            return 0;
        }

        int m = text1.length(), n = text2.length();
        int[] maxLength = new int[1];

        int[][] dp = new int[m][n];
        for (int i = 0; i < m; i++) {
            Arrays.fill(dp[i], -1);
        }

        longestCommonSubstringMemoized(m - 1, text1, n - 1, text2, maxLength, dp);

        return maxLength[0];
    }

    /**
     * Helper method for memoized longest common substring calculation.
     *
     * @param idx1 current index in text1
     * @param text1 first string
     * @param idx2 current index in text2
     * @param text2 second string
     * @param maxLength single-element holder for the best length seen so far
     * @param dp memoization table; dp[i][j] is the run length ending at i and j, -1 if not computed
     * @return length of the common substring ending at idx1 and idx2; 0 if either index is negative
     */
    private int longestCommonSubstringMemoized(int idx1, String text1, int idx2, String text2, int[] maxLength, int[][] dp) {
        if (idx1 < 0 || idx2 < 0) {
            return 0;
        }

        if (dp[idx1][idx2] != -1) {
            return dp[idx1][idx2];
        }

        int length = 0;
        if (text1.charAt(idx1) == text2.charAt(idx2)) {
            length = 1 +  longestCommonSubstringMemoized(idx1 - 1, text1, idx2 - 1, text2, maxLength, dp);
            maxLength[0] = Math.max(length, maxLength[0]);
        }

        longestCommonSubstringMemoized(idx1 - 1, text1, idx2, text2, maxLength, dp);
        longestCommonSubstringMemoized(idx1, text1, idx2 - 1, text2, maxLength, dp);

        dp[idx1][idx2] = length;

        return dp[idx1][idx2];
    }

    /**
     * Finds the length of the longest common substring using tabulation (Bottom-Up DP).
     *
     * <p>dp[i][j] is the length of the common substring ending at text1[i-1] and
     * text2[j-1]: {@code 1 + dp[i-1][j-1]} on a match, otherwise 0. The answer is the
     * largest value anywhere in the table.
     *
     * <p>Time Complexity: O(m*n) - Fills entire DP table
     * <p>Space Complexity: O(m*n) - DP table
     *
     * @param text1 first string
     * @param text2 second string
     * @return length of longest common substring, or 0 if either string is null
     */
    public int longestCommonSubstringBottomUp(String text1, String text2) {
        if (text1 == null || text2 == null) {
            return 0;
        }

        int m = text1.length(), n = text2.length(), length = 0;
        int[] maxLength = new int[1];

        int[][] dp = new int[m + 1][n + 1];
        for (int i = 1; i <= m; i++) {
            for (int j = 1; j <= n; j++) {
                length = 0;
                if (text1.charAt(i - 1) == text2.charAt(j - 1)) {
                    length = 1 +  dp[i - 1][j - 1];
                    maxLength[0] = Math.max(length, maxLength[0]);
                }

                dp[i][j] = length;
            }
        }

        return maxLength[0];
    }

    /**
     * Finds the length of the longest common substring with space optimization.
     *
     * <p>Each row only depends on the previous row (the diagonal cell), so only two
     * rows are kept instead of the full 2D table.
     *
     * <p>Time Complexity: O(m*n) - Same as tabulation
     * <p>Space Complexity: O(n) - Two rows of size n+1
     *
     * @param text1 first string
     * @param text2 second string
     * @return length of longest common substring, or 0 if either string is null
     */
    public int longestCommonSubstringSpaceOptimized(String text1, String text2) {
        if (text1 == null || text2 == null) {
            return 0;
        }

        int m = text1.length(), n = text2.length(), length = 0;
        int[] maxLength = new int[1];

        int[] prev = new int[n + 1], current;
        for (int i = 1; i <= m; i++) {
            current = new int[n + 1];
            for (int j = 1; j <= n; j++) {
                length = 0;
                if (text1.charAt(i - 1) == text2.charAt(j - 1)) {
                    length = 1 +  prev[j - 1];
                    maxLength[0] = Math.max(length, maxLength[0]);
                }

                current[j] = length;
            }

            prev = current;
        }

        return maxLength[0];
    }

    /**
     * Runs every approach on sample inputs and checks each against the expected length.
     *
     * @param args command-line arguments (not used)
     */
    public static void main(String[] args) {
        String[][] inputs = {
                {"abcd", "abzd"},          // "ab": the match is broken by 'c' vs 'z'
                {"abcde", "abfce"},        // "ab"
                {"zxabcdezy", "yzabcdezx"}, // "abcdez"
                {"abc", "def"},            // no common characters
                {"abc", "abc"},            // identical strings
                {"abcde", "ace"},          // LCS is 3, but the substring is only 1
                {"xyzabc", "abcxyz"},      // two candidates of length 3
                {"a", "a"},                // single matching character
                {"", "abc"},               // empty string
                {"aaaa", "aa"},            // repeated characters
        };
        int[] expected = {2, 2, 6, 0, 3, 1, 3, 1, 0, 2};

        LongestCommonSubstring solver = new LongestCommonSubstring();
        for (int t = 0; t < inputs.length; t++) {
            String s1 = inputs[t][0], s2 = inputs[t][1];
            int rec = solver.longestCommonSubstring(s1, s2);
            int memo = solver.longestCommonSubstringMemoized(s1, s2);
            int tab = solver.longestCommonSubstringBottomUp(s1, s2);
            int opt = solver.longestCommonSubstringSpaceOptimized(s1, s2);
            boolean ok = rec == expected[t] && memo == expected[t] && tab == expected[t] && opt == expected[t];
            System.out.println((ok ? "PASS" : "FAIL") + " - (\"" + s1 + "\", \"" + s2 + "\") (expected "
                    + expected[t] + ", rec " + rec + ", memo " + memo + ", tab " + tab + ", opt " + opt + ")");
        }

        // null input is treated as no common substring
        System.out.println((solver.longestCommonSubstringBottomUp(null, "abc") == 0 ? "PASS" : "FAIL")
                + " - (null, \"abc\") (expected 0)");
    }
}
