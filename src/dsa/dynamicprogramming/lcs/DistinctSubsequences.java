package dsa.dynamicprogramming.lcs;

import java.util.Arrays;

/**
 * Distinct Subsequences Problem.
 *
 * <p>Given two strings s and t, count the number of distinct subsequences of s that
 * equal t. Two subsequences are different if they use different index positions in s,
 * even when they spell the same string. A subsequence keeps the relative order of
 * characters but need not be contiguous.
 *
 * <p>Recurrence, where {@code dp[i][j]} is the number of ways the first i characters
 * of s can form the first j characters of t:
 * <ul>
 *   <li>Match ({@code s[i-1] == t[j-1]}): {@code dp[i][j] = dp[i-1][j-1] + dp[i-1][j]} -
 *       either use this character of s, or skip it</li>
 *   <li>No match: {@code dp[i][j] = dp[i-1][j]} - this character of s cannot be used</li>
 *   <li>Base cases: {@code dp[i][0] = 1} (the empty string can be formed in exactly one
 *       way: pick nothing) and {@code dp[0][j] = 0} for j &gt; 0</li>
 * </ul>
 *
 * <p>This implementation provides five approaches with increasing optimization:
 * <ul>
 *   <li>Recursion - Explores all possibilities</li>
 *   <li>Memoization (Top-Down DP) - Caches overlapping subproblems</li>
 *   <li>Tabulation (Bottom-Up DP) - Iteratively fills DP table</li>
 *   <li>Space Optimization - Uses only two arrays instead of 2D table</li>
 *   <li>Single-Array Space Optimization - Updates one array in place, right to left</li>
 * </ul>
 *
 * <p>Example: For s = "rabbbit" and t = "rabbit", there are 3 ways to choose which
 * 'b' to drop, so the answer is 3.
 *
 * <p>Note: results are stored in {@code int}, so inputs with more than
 * {@code Integer.MAX_VALUE} distinct subsequences overflow.
 *
 * @author Mohanakrishna, Vanamala Hariprasad
 * @version 1.0
 * @see LongestCommonSubsequence
 */
public class DistinctSubsequences {

    /**
     * Counts the distinct subsequences of s that equal t using plain recursion.
     *
     * <p>Time Complexity: O(2^n) - On a match each call branches into two calls,
     * and overlapping subproblems are recomputed
     * <p>Space Complexity: O(n) - Maximum recursion depth
     *
     * @param s source string
     * @param t target string
     * @return number of distinct subsequences of s equal to t
     */
    public int numDistinct(String s, String t) {
        int n = s.length(), m = t.length();

        return distinctSubsequences(n - 1, s, m - 1, t);
    }

    /**
     * Recursive helper that counts the ways s[0..i] can form t[0..j].
     *
     * @param i current index in s
     * @param s source string
     * @param j current index in t
     * @param t target string
     * @return number of ways; 1 once t is fully matched (j &lt; 0), 0 once s runs out first
     */
    private int distinctSubsequences(int i, String s, int j, String t) {
        // All of t has been matched: this choice of characters is one valid subsequence
        if (j < 0) {
            return 1;
        }

        if (i < 0) {
            return 0;
        }

        if (s.charAt(i) == t.charAt(j)) {
            // Match: use this character (move both back) or skip it (move only s back)
            return distinctSubsequences(i - 1, s, j - 1, t) + distinctSubsequences(i - 1, s, j, t);
        }

        // No match: this character of s cannot be used
        return distinctSubsequences(i - 1, s, j, t);
    }

    /**
     * Counts the distinct subsequences of s that equal t using memoization (Top-Down DP).
     *
     * <p>Same recursion as {@link #numDistinct(String, String)}, but each (i, j) pair is
     * solved once and cached.
     *
     * <p>Time Complexity: O(n*m) - Each state computed once
     * <p>Space Complexity: O(n*m) - DP table, plus O(n) recursion stack
     *
     * @param s source string
     * @param t target string
     * @return number of distinct subsequences of s equal to t
     */
    public int numDistinctMemoized(String s, String t) {
        int n = s.length(), m = t.length();
        int[][] dp = new int[n][m];
        for (int i = 0; i < n; i++) {
            Arrays.fill(dp[i], -1);
        }

        return distinctSubsequencesMemoized(n - 1, s, m - 1, t, dp);
    }

    /**
     * Helper method for memoized distinct subsequence counting.
     *
     * @param i current index in s
     * @param s source string
     * @param j current index in t
     * @param t target string
     * @param dp memoization table; dp[i][j] is the number of ways, -1 if not computed
     * @return number of ways s[0..i] can form t[0..j]
     */
    private int distinctSubsequencesMemoized(int i, String s, int j, String t, int[][] dp) {
        if (j < 0) {
            return 1;
        }

        if (i < 0) {
            return 0;
        }

        if (dp[i][j] != -1) {
            return dp[i][j];
        }

        if (s.charAt(i) == t.charAt(j)) {
            dp[i][j] = distinctSubsequencesMemoized(i - 1, s, j - 1, t, dp) + distinctSubsequencesMemoized(i - 1, s, j, t, dp);
        } else {
            dp[i][j] = distinctSubsequencesMemoized(i - 1, s, j, t, dp);
        }

        return dp[i][j];
    }

    /**
     * Counts the distinct subsequences of s that equal t using tabulation (Bottom-Up DP).
     *
     * <p>Builds the DP table iteratively; {@code dp[i][0] = 1} for every i since the
     * empty target can always be formed in exactly one way.
     *
     * <p>Time Complexity: O(n*m) - Fills entire DP table
     * <p>Space Complexity: O(n*m) - DP table
     *
     * @param s source string
     * @param t target string
     * @return number of distinct subsequences of s equal to t
     */
    public int numDistinctBottomUp(String s, String t) {
        int n = s.length(), m = t.length();
        int[][] dp = new int[n + 1][m + 1];
        for (int i = 0; i <= n; i++) {
            dp[i][0] = 1;
        }

        for (int i = 1; i <= n; i++) {
            for (int j = 1; j <= m; j++) {
                if (s.charAt(i - 1) == t.charAt(j - 1)) {
                    dp[i][j] = dp[i - 1][j - 1] + dp[i - 1][j];
                } else {
                    dp[i][j] = dp[i - 1][j];
                }
            }
        }

        return dp[n][m];
    }

    /**
     * Counts the distinct subsequences of s that equal t with space optimization.
     *
     * <p>Each row only depends on the previous row, so only two rows are kept instead
     * of the full 2D table.
     *
     * <p>Time Complexity: O(n*m) - Same as tabulation
     * <p>Space Complexity: O(m) - Two rows of size m+1
     *
     * @param s source string
     * @param t target string
     * @return number of distinct subsequences of s equal to t
     */
    public int numDistinctSpaceOptimized(String s, String t) {
        int n = s.length(), m = t.length();
        int[] prev = new int[m + 1];
        prev[0] = 1;

        for (int i = 1; i <= n; i++) {
            int[] current = new int[m + 1];
            current[0] = 1;

            for (int j = 1; j <= m; j++) {
                if (s.charAt(i - 1) == t.charAt(j - 1)) {
                    current[j] = prev[j - 1] + prev[j];
                } else {
                    current[j] = prev[j];
                }
            }

            prev = current;
        }

        return prev[m];
    }

    /**
     * Counts the distinct subsequences of s that equal t using a single 1D array.
     *
     * <p>{@code dp[j]} holds the number of ways to form the first j characters of t from
     * the characters of s seen so far. Iterating j from right to left means
     * {@code dp[j-1]} still holds the previous row's value when it is read, so the array
     * can be updated in place. On no match, {@code dp[j]} is already correct (it equals
     * the previous row's value), so nothing is done.
     *
     * <p>Time Complexity: O(n*m) - Same as tabulation
     * <p>Space Complexity: O(m) - One array of size m+1
     *
     * @param s source string
     * @param t target string
     * @return number of distinct subsequences of s equal to t
     */
    public int numDistinctSpaceOptimized2(String s, String t) {
        int n = s.length(), m = t.length();
        int[] dp = new int[m + 1];
        dp[0] = 1;

        for (int i = 1; i <= n; i++) {
            for (int j = m; j >= 1; j--) {
                if (s.charAt(i - 1) == t.charAt(j - 1)) {
                    dp[j] = dp[j - 1] + dp[j];
                }
            }
        }

        return dp[m];
    }

    /**
     * Runs every approach on sample inputs and checks each against the expected count.
     *
     * @param args command-line arguments (not used)
     */
    public static void main(String[] args) {
        String[][] inputs = {
                {"rabbbit", "rabbit"},     // 3: which of the three 'b's is dropped
                {"babgbag", "bag"},        // 5
                {"abc", "abc"},            // identical strings: 1
                {"abc", "abcd"},           // t longer than s: 0
                {"abc", "def"},            // no common characters: 0
                {"aaa", "aa"},             // repeated characters: C(3,2) = 3
                {"aaaa", "aa"},            // repeated characters: C(4,2) = 6
                {"a", "a"},                // single matching character
                {"ddd", "dd"},             // 3
                {"abcde", "ace"},          // 1
                {"", "a"},                 // empty source: 0
                {"abc", ""},               // empty target: exactly 1 way (pick nothing)
                {"", ""},                  // both empty: 1
        };
        int[] expected = {3, 5, 1, 0, 0, 3, 6, 1, 3, 1, 0, 1, 1};

        DistinctSubsequences solver = new DistinctSubsequences();
        for (int k = 0; k < inputs.length; k++) {
            String s = inputs[k][0], t = inputs[k][1];
            String label = "(\"" + s + "\", \"" + t + "\") (expected " + expected[k];
            try {
                int rec = solver.numDistinct(s, t);
                int memo = solver.numDistinctMemoized(s, t);
                int tab = solver.numDistinctBottomUp(s, t);
                int opt = solver.numDistinctSpaceOptimized(s, t);
                int opt2 = solver.numDistinctSpaceOptimized2(s, t);
                boolean ok = rec == expected[k] && memo == expected[k] && tab == expected[k]
                        && opt == expected[k] && opt2 == expected[k];
                System.out.println((ok ? "PASS" : "FAIL") + " - " + label + ", rec " + rec + ", memo " + memo
                        + ", tab " + tab + ", opt " + opt + ", opt2 " + opt2 + ")");
            } catch (RuntimeException e) {
                System.out.println("FAIL - " + label + ", threw " + e.getClass().getSimpleName() + ")");
            }
        }
    }
}
