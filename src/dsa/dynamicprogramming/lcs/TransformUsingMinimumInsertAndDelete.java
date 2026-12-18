package dsa.dynamicprogramming.lcs;

/**
 * Minimum Insertions and Deletions to Convert One String to Another.
 *
 * <p>Given two strings, find the minimum number of operations (insert a character or
 * delete a character) needed to transform text1 into text2.
 *
 * <p>Key idea: the characters that belong to the Longest Common Subsequence (LCS) can
 * stay untouched. Everything else in text1 must be deleted, and everything else in
 * text2 must be inserted:
 * <pre>
 *     deletions  = m - LCS
 *     insertions = n - LCS
 *     minOperations = (m - LCS) + (n - LCS) = m + n - 2 * LCS
 * </pre>
 * where m and n are the lengths of text1 and text2. The LCS is computed with the
 * space-optimized (two-row) tabulation.
 *
 * <p>Example: For text1 = "heap" and text2 = "pea", the LCS is "ea" (length 2), so
 * 4 + 3 - 2 * 2 = 3 operations: delete 'h', delete 'p' (leaving "ea"), insert 'p'.
 *
 * @author Mohanakrishna, Vanamala Hariprasad
 * @version 1.0
 * @see LongestCommonSubsequence
 */
public class TransformUsingMinimumInsertAndDelete {

    /**
     * Finds the minimum number of insertions and deletions to convert text1 into text2.
     *
     * <p>Computes the LCS length and applies {@code m + n - 2 * LCS}. The strings are
     * swapped first so that the rows are sized by the shorter one; the result is
     * unchanged because the formula is symmetric in m and n.
     *
     * <p>Time Complexity: O(m*n) - Fills every cell of the LCS table
     * <p>Space Complexity: O(min(m, n)) - Two rows sized by the shorter string
     *
     * @param text1 the string to transform
     * @param text2 the target string
     * @return minimum number of insert and delete operations; 0 if the strings are equal
     */
    public int minOperations(String text1, String text2) {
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
                    // Match: extend the LCS of the two shorter prefixes
                    current[j] = 1 + prev[j - 1];
                } else {
                    // No match: skip a character from either string
                    current[j] = Math.max(prev[j], current[j - 1]);
                }
            }

            prev = current;
        }

        // prev[n] is the LCS length: delete (m - LCS) characters, insert (n - LCS) characters
        return m + n - (2 * prev[n]);
    }

    /**
     * Runs the solution on sample inputs and checks each against the expected count.
     *
     * @param args command-line arguments (not used)
     */
    public static void main(String[] args) {
        String[][] inputs = {
                {"heap", "pea"},         // LCS "ea": delete 'h', 'p' and insert 'p'
                {"abcd", "anc"},         // LCS "ac": delete 'b', 'd', insert 'n'
                {"abc", "abc"},          // identical strings
                {"abc", "def"},          // no common characters: delete 3, insert 3
                {"", "abc"},             // empty source: insert everything
                {"abc", ""},             // empty target: delete everything
                {"", ""},                // both empty
                {"a", "a"},              // single matching character
                {"sea", "eat"},          // LCS "ea": delete 's', insert 't'
                {"abcdef", "fedcba"},    // reversed: LCS length 1
                {"aaaa", "aa"},          // repeated characters: delete 2
                {"intention", "execution"}, // LCS "etion"
        };
        int[] expected = {3, 3, 0, 6, 3, 3, 0, 0, 2, 10, 2, 8};

        TransformUsingMinimumInsertAndDelete solver = new TransformUsingMinimumInsertAndDelete();
        for (int t = 0; t < inputs.length; t++) {
            String s1 = inputs[t][0], s2 = inputs[t][1];
            int actual = solver.minOperations(s1, s2);
            int reverse = solver.minOperations(s2, s1);
            boolean ok = actual == expected[t] && reverse == expected[t];
            System.out.println((ok ? "PASS" : "FAIL") + " - (\"" + s1 + "\", \"" + s2 + "\") (expected "
                    + expected[t] + ", actual " + actual + ", reversed " + reverse + ")");
        }
    }
}
