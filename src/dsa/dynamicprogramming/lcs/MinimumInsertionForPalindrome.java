package dsa.dynamicprogramming.lcs;

/**
 * Minimum Insertions to Make a String Palindrome.
 *
 * <p>Given a string, find the minimum number of characters that must be inserted
 * (at any positions) to turn it into a palindrome.
 *
 * <p>Key idea: the characters that already form the Longest Palindromic Subsequence
 * (LPS) can stay where they are. Every other character needs a mirror copy inserted
 * on the opposite side. So:
 * <pre>
 *     minInsertions(s) = s.length() - LPS(s)
 * </pre>
 * and LPS(s) is itself the LCS of {@code s} and {@code reverse(s)}, so this problem
 * reduces to Longest Common Subsequence.
 *
 * <p>Example: For s = "mbadm", the LPS is "mam" (or "mbm") with length 3, so
 * 5 - 3 = 2 insertions are needed (e.g. "mbdadbm").
 *
 * @author Mohanakrishna, Vanamala Hariprasad
 * @version 1.0
 * @see LongestPalindromicSubsequence
 * @see LongestCommonSubsequence
 */
public class MinimumInsertionForPalindrome {

    /**
     * Finds the minimum number of insertions needed to make the string a palindrome.
     *
     * <p>Computes the Longest Palindromic Subsequence (the LCS of the string and its
     * reverse) and returns the number of characters left outside it.
     *
     * <p>Time Complexity: O(n^2) - LCS of two strings of length n
     * <p>Space Complexity: O(n) - Two rows of the LCS table
     *
     * @param s input string
     * @return minimum number of insertions; 0 if the string is null or already a palindrome
     */
    public int minInsertions(String s) {
        if (s == null) {
            return 0;
        }

        String s2 = new StringBuilder(s).reverse().toString();
        int m = s.length();
        int n = s2.length();

        int[] prev = new int[n + 1];
        for (int i = 1; i <= m; i++) {
            int[] current = new int[n + 1];
            for (int j = 1; j <= n; j++) {
                if (s.charAt(i - 1) == s2.charAt(j - 1)) {
                    current[j] = 1 + prev[j - 1];
                } else {
                    current[j] = Math.max(prev[j], current[j - 1]);
                }
            }

            prev = current;
        }

        // n - Longest Palindromic Subsequence
        return n - prev[m];
    }

    /**
     * Runs the solution on sample inputs and checks each against the expected count.
     *
     * @param args command-line arguments (not used)
     */
    public static void main(String[] args) {
        String[] inputs = {
                "zzazz",    // already a palindrome
                "mbadm",    // LPS "mam": 2 insertions -> "mbdadbm"
                "leetcode", // LPS "eee": 5 insertions
                "a",        // single character is a palindrome
                "ab",       // 1 insertion -> "aba"
                "abcd",     // all distinct: 3 insertions -> "abcdcba"
                "aebcbda",  // LPS "abcba": 2 insertions
                "race",     // 3 insertions -> "ecarace"
                "abcba",    // odd-length palindrome
                "",         // empty string
        };
        int[] expected = {0, 2, 5, 0, 1, 3, 2, 3, 0, 0};

        MinimumInsertionForPalindrome solver = new MinimumInsertionForPalindrome();
        for (int t = 0; t < inputs.length; t++) {
            int actual = solver.minInsertions(inputs[t]);
            System.out.println((actual == expected[t] ? "PASS" : "FAIL") + " - \"" + inputs[t]
                    + "\" (expected " + expected[t] + ", actual " + actual + ")");
        }

        // null input is treated as needing no insertions
        System.out.println((solver.minInsertions(null) == 0 ? "PASS" : "FAIL") + " - null (expected 0)");
    }
}
