package dsa.dynamicprogramming.lcs;

/**
 * Longest Palindromic Subsequence (LPS) Problem.
 *
 * <p>Given a string, find the length of its longest subsequence that is also a palindrome.
 * A subsequence keeps the relative order of characters but need not be contiguous.
 *
 * <p>Key idea: a palindrome reads the same forwards and backwards, so any palindromic
 * subsequence of {@code s} is also a subsequence of {@code reverse(s)}. Therefore:
 * <pre>
 *     LPS(s) = LCS(s, reverse(s))
 * </pre>
 * This reduces the problem to Longest Common Subsequence, solved here with the
 * space-optimized (two-row) tabulation.
 *
 * <p>Example: For s = "bbbab", the LPS is "bbbb" with length 4.
 *
 * @author Mohanakrishna, Vanamala Hariprasad
 * @version 1.0
 * @see LongestCommonSubsequence
 * @see MinimumInsertionForPalindrome
 */
public class LongestPalindromicSubsequence {

    /**
     * Finds the length of the longest palindromic subsequence.
     *
     * <p>Reverses the string and runs the space-optimized LCS between the string and
     * its reverse. {@code current[j]} holds the LCS length of the first i characters of
     * {@code s} and the first j characters of the reversed string.
     *
     * <p>Time Complexity: O(n^2) - LCS of two strings of length n
     * <p>Space Complexity: O(n) - Reversed copy of the string plus two rows of size n+1
     *
     * @param s input string
     * @return length of longest palindromic subsequence, or 0 if the string is null
     */
    public int longestPalindromeSubsequence(String s) {
        if (s == null) {
            return 0;
        }

        // The LPS of s is the LCS of s and its reverse
        String s2 = new StringBuilder(s).reverse().toString();
        int m = s.length();
        int n = s2.length();

        int[] prev = new int[n + 1];
        for (int i = 1; i <= m; i++) {
            int[] current = new int[n + 1];
            for (int j = 1; j <= n; j++) {
                if (s.charAt(i - 1) == s2.charAt(j - 1)) {
                    // Match: extend the LCS of the two shorter prefixes
                    current[j] = 1 + prev[j - 1];
                } else {
                    // No match: skip a character from either string
                    current[j] = Math.max(prev[j], current[j - 1]);
                }
            }

            prev = current;
        }

        // m == n here (s2 is the reverse of s), so prev[m] is the last cell of the row
        return prev[m];
    }

    /**
     * Runs the solution on sample inputs and checks each against the expected length.
     *
     * @param args command-line arguments (not used)
     */
    public static void main(String[] args) {
        String[] inputs = {
                "bbbab",       // "bbbb"
                "cbbd",        // "bb"
                "racecar",     // already a palindrome: the whole string
                "abcd",        // all distinct: any single character
                "a",           // single character
                "",            // empty string
                "aaaa",        // all the same character
                "agbdba",      // "abdba"
                "character",   // "carac"
                "abba",        // even-length palindrome
                "bananas",     // "anana"
        };
        int[] expected = {4, 2, 7, 1, 1, 0, 4, 5, 5, 4, 5};

        LongestPalindromicSubsequence solver = new LongestPalindromicSubsequence();
        for (int t = 0; t < inputs.length; t++) {
            int actual = solver.longestPalindromeSubsequence(inputs[t]);
            System.out.println((actual == expected[t] ? "PASS" : "FAIL") + " - \"" + inputs[t]
                    + "\" (expected " + expected[t] + ", actual " + actual + ")");
        }

        // null input is treated as having no palindromic subsequence
        System.out.println((solver.longestPalindromeSubsequence(null) == 0 ? "PASS" : "FAIL")
                + " - null (expected 0)");
    }
}
