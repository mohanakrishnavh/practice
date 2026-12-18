package dsa.dynamicprogramming.lcs;

/**
 * Shortest Common Supersequence (SCS) Problem.
 *
 * <p>Given two strings, return the shortest string that has both of them as
 * subsequences. A subsequence keeps the relative order of characters but need not be
 * contiguous.
 *
 * <p>Key idea: the characters in the Longest Common Subsequence (LCS) only need to
 * appear once; every other character from either string must be added. So:
 * <pre>
 *     length(SCS) = m + n - LCS
 * </pre>
 * The string itself is built by filling the LCS table and then backtracking from
 * {@code dp[m][n]}:
 * <ul>
 *   <li>If the characters match, emit it once and move diagonally.</li>
 *   <li>Otherwise, emit the character from the side we move away from (up emits
 *       text1's character, left emits text2's character), following the larger neighbour.</li>
 *   <li>When one string is used up, emit whatever remains of the other.</li>
 * </ul>
 *
 * <p>Example: For text1 = "abac" and text2 = "cab", the LCS is "ab" (length 2), so the
 * SCS has length 4 + 3 - 2 = 5, e.g. "cabac".
 *
 * <p>When several shortest supersequences exist, only one of them is returned; which one
 * depends on the tie-break when moving up vs. left.
 *
 * @author Mohanakrishna, Vanamala Hariprasad
 * @version 1.0
 * @see LongestCommonSubsequence
 * @see PrintLongestCommonSubsequence
 */
public class ShortestCommonSupersequence {

    /**
     * Returns one shortest string that contains both inputs as subsequences.
     *
     * <p>Step 1 fills the LCS tabulation table, where {@code dp[i][j]} is the LCS length
     * of the prefixes text1[0..i-1] and text2[0..j-1]. Step 2 walks back from
     * {@code dp[m][n]}, emitting characters in reverse order, then reverses the result.
     *
     * <p>Time Complexity: O(m*n) - Filling the DP table; the backtrack adds only O(m+n)
     * <p>Space Complexity: O(m*n) - DP table (plus O(m+n) for the result)
     *
     * @param text1 first string
     * @param text2 second string
     * @return one shortest common supersequence
     */
    public String shortestCommonSupersequence(String text1, String text2) {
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

        // Backtrack from the bottom-right cell; characters are collected in reverse order
        StringBuilder sb = new StringBuilder();
        int i = m, j = n;
        while (i > 0 && j > 0) {
            if (text1.charAt(i - 1) == text2.charAt(j - 1)) {
                // Match: a shared character is emitted only once
                sb.append(text1.charAt(i - 1));
                i--;
                j--;
            } else if (dp[i - 1][j] > dp[i][j - 1]) {
                // Moving up: text1's character is not shared, so it must be emitted
                sb.append(text1.charAt(i - 1));
                i--;
            } else {
                // Moving left: text2's character is not shared, so it must be emitted
                sb.append(text2.charAt(j - 1));
                j--;
            }
        }

        // One string is exhausted: the rest of the other must be emitted as is
        while (i > 0) sb.append(text1.charAt(--i));
        while (j > 0) sb.append(text2.charAt(--j));

        return sb.reverse().toString();
    }

    /**
     * Checks whether {@code sub} is a subsequence of {@code s} (test helper).
     *
     * <p>Time Complexity: O(s.length()) - Single pass with a pointer into sub
     * <p>Space Complexity: O(1)
     *
     * @param sub candidate subsequence
     * @param s string to search in
     * @return true if all characters of sub appear in s in the same order
     */
    private static boolean isSubsequence(String sub, String s) {
        int k = 0;
        for (int i = 0; i < s.length() && k < sub.length(); i++) {
            if (s.charAt(i) == sub.charAt(k)) {
                k++;
            }
        }

        return k == sub.length();
    }

    /**
     * Runs the solution on sample inputs. A shortest supersequence is not unique, so each
     * result is checked by its length and by containing both inputs as subsequences.
     *
     * @param args command-line arguments (not used)
     */
    public static void main(String[] args) {
        String[][] inputs = {
                {"abac", "cab"},         // LCS "ab": length 5, e.g. "cabac"
                {"geek", "eke"},         // LCS "ek": length 5, e.g. "geeke"
                {"brute", "groot"},      // LCS "rt": length 5 + 5 - 2 = 8
                {"abc", "abc"},          // identical strings: the string itself
                {"abc", "def"},          // no common characters: concatenation, length 6
                {"", "abc"},             // empty first string
                {"abc", ""},             // empty second string
                {"", ""},                // both empty
                {"a", "a"},              // single matching character
                {"abcd", "abzd"},        // LCS "abd": length 5
                {"aaaa", "aa"},          // "aa" is a subsequence of "aaaa": length 4
                {"abcdef", "fedcba"},    // reversed: LCS length 1, so length 11
        };
        int[] expectedLength = {5, 5, 8, 3, 6, 3, 3, 0, 1, 5, 4, 11};

        ShortestCommonSupersequence solver = new ShortestCommonSupersequence();
        for (int t = 0; t < inputs.length; t++) {
            String s1 = inputs[t][0], s2 = inputs[t][1];
            String scs = solver.shortestCommonSupersequence(s1, s2);
            boolean ok = scs.length() == expectedLength[t] && isSubsequence(s1, scs) && isSubsequence(s2, scs);
            System.out.println((ok ? "PASS" : "FAIL") + " - (\"" + s1 + "\", \"" + s2 + "\") (expected length "
                    + expectedLength[t] + ", got \"" + scs + "\")");
        }
    }
}
