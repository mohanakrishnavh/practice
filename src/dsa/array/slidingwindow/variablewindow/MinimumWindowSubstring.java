package dsa.array.slidingwindow.variablewindow;

import java.util.HashMap;
import java.util.Map;

/**
 * MinimumWindowSubstring
 * 
 * Finds the smallest substring of {@code s} that contains every character of {@code t}
 * (including duplicates) (LeetCode 76) using a variable-size sliding window.
 *
 * <p>The window grows on the right until all required characters are covered, then shrinks from
 * the left to find the smallest valid window, recording the best start/end seen. A counter tracks how
 * many distinct characters of {@code t} are still not fully satisfied.
 *
 * <p>Time complexity: O(n + m). Space complexity: O(m) for the required-character map.
 *
 * @author Mohanakrishna, Vanamala Hariprasad
 * @version 1.0
 */
public class MinimumWindowSubstring {
    /**
     * Returns the minimum window of {@code s} containing all characters of {@code t}.
     *
     * @param s the string to search
     * @param t the string whose characters (with multiplicity) must be covered
     * @return the smallest such substring, or an empty string if none exists
     */
    public static String minWindow(String s, String t) {
        Map<Character, Integer> frequency = new HashMap<>();
        char ch;
        for (int i = 0; i < t.length(); i++) {
            ch = t.charAt(i);
            frequency.put(ch, frequency.getOrDefault(ch, 0) + 1);
        }

        int count = frequency.size();
        int start = -1, end = -1, minLength = Integer.MAX_VALUE;
        int i = 0, j = 0;
        while(j < s.length()) {
            ch = s.charAt(j);
            if (frequency.containsKey(ch)) {
                frequency.put(ch, frequency.get(ch) - 1);

                if (frequency.get(ch) == 0) {
                    count--;
                }
            }

            while(count == 0) {
                if (j - i + 1 < minLength) {
                    start = i;
                    end = j + 1;
                    minLength = j - i + 1;
                }

                ch = s.charAt(i);
                if (frequency.containsKey(ch)) {
                    frequency.put(ch, frequency.get(ch) + 1);

                    if (frequency.get(ch) == 1) {
                        count++;
                    }
                }

                i++;
            }

            j++;
        }

        if (start != -1 && end != -1) {
            return s.substring(start, end);
        }

        return "";
    }

    /**
     * Demo driver with sample inputs.
     *
     * @param args unused command-line arguments
     */
    public static void main(String[] args) {
        System.out.println(minWindow("ADOBECODEBANC", "ABC"));
    }
}
