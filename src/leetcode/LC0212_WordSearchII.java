package leetcode;

import java.util.HashMap;
import java.util.Map;
import java.util.List;
import java.util.ArrayList;

/**
 * LeetCode Problem 212: Word Search II
 * Difficulty: Hard
 *
 * <p>Given an {@code m x n} board of characters and a list of strings {@code words}, return all
 * words on the board. Each word must be constructed from letters of sequentially adjacent cells,
 * where adjacent cells are horizontally or vertically neighboring. The same letter cell may not be
 * used more than once in a word.
 *
 * <p>Example 1:
 * <pre>
 * Input: board = [["o","a","a","n"],["e","t","a","e"],["i","h","k","r"],["i","f","l","v"]],
 *        words = ["oath","pea","eat","rain"]
 * Output: ["eat","oath"]
 * </pre>
 *
 * <p>Example 2:
 * <pre>
 * Input: board = [["a","b"],["c","d"]], words = ["abcb"]
 * Output: []
 * </pre>
 *
 * <p>Constraints: {@code 1 <= m, n <= 12}, {@code board[i][j]} is a lowercase English letter,
 * {@code 1 <= words.length <= 3 * 10^4}, {@code 1 <= words[i].length <= 10}, {@code words[i]}
 * consists of lowercase English letters, and all the strings of {@code words} are unique.
 *
 * <p><b>Idea:</b> put all the words in a trie, then run one DFS from every cell that walks the
 * board and the trie together, stopping as soon as the path isn't a prefix of any word. A found
 * word's end mark is cleared so it's added once, and cells on the path are marked {@code '#'}.
 *
 * <p>Time complexity: O(W * L + m * n * 4 * 3^(L - 1)). Space complexity: O(W * L).
 *
 * @author Mohanakrishna, Vanamala Hariprasad
 * @version 1.0
 * @see dsa.trie.problems.WordSearchII
 */
public class LC0212_WordSearchII {

    /**
     * A trie node: a map from the next letter to its child node. A node that ends a word has
     * {@code isEndOfWord} set and keeps the whole word in {@code word}.
     */
    public class TrieNode {
        boolean isEndOfWord;
        Map<Character, TrieNode> children;
        String word;

        /** Creates a node with no children that doesn't end a word. */
        public TrieNode() {
            children = new HashMap<>();
        }
    }

    /** Root of the trie of words; it holds no letter itself. */
    TrieNode root;

    /**
     * Returns every word from {@code words} that can be spelled on {@code board}.
     *
     * <p>Builds a trie of all the words, then starts a DFS from every cell with the trie root.
     *
     * <p>Time Complexity: O(W * L + m * n * 4 * 3^(L - 1)), W words, longest word L, board
     * {@code m x n}
     * <p>Space Complexity: O(W * L) for the trie, plus O(L) for the recursion stack
     *
     * @param board  grid of letters; it is changed during the search but restored before returning
     * @param words  the words to look for
     * @return the words found, each once, in the order they were found
     */
    public List<String> findWords(char[][] board, String[] words) {
        List<String> result = new ArrayList<>();
        root = new TrieNode();
        for (String word: words) {
            insert(word);
        }

        for (int i = 0; i < board.length; i++) {
            for (int j = 0; j < board[i].length; j++) {
                dfs(board, i, j, root, result);
            }
        }

        return result;
    }

    /**
     * DFS from cell {@code (i, j)}, where {@code current} is the trie node for the letters
     * already on the path.
     *
     * <p>Stops if the cell is off the board, already on the path ({@code '#'}), or its letter
     * doesn't continue any word from {@code current}. Otherwise it moves to the child trie node,
     * adds that node's word if it ends one (and clears the mark so it's added only once), marks
     * the cell, tries all 4 neighbours, and restores the cell when it backtracks.
     *
     * <p>Time Complexity: O(4 * 3^(L - 1)) per start cell, L = length of the longest word
     *
     * @param board   grid of letters, with cells on the current path set to {@code '#'}
     * @param i       row index
     * @param j       column index
     * @param current trie node for the path so far
     * @param result  list the found words are added to
     */
    private void dfs(char[][] board, int i, int j, TrieNode current, List<String> result) {
        if (i < 0 || i >= board.length || j < 0 || j >= board[i].length || board[i][j] == '#' || !current.children.containsKey(board[i][j])) {
            return;
        }

        current = current.children.get(board[i][j]);
        if (current.isEndOfWord) {
            result.add(current.word);
            current.isEndOfWord = false;
        }

        char temp = board[i][j];
        board[i][j] = '#';

        dfs(board, i + 1, j, current, result);
        dfs(board, i - 1, j, current, result);
        dfs(board, i, j + 1, current, result);
        dfs(board, i, j - 1, current, result);

        board[i][j] = temp;
    }

    /**
     * Adds {@code word} to the trie, creating any missing nodes, and marks its last node as the end
     * of the word with the word stored on it.
     *
     * <p>Time Complexity: O(L), L = length of the word
     *
     * @param word the word to add
     */
    private void insert(String word) {
        TrieNode current = root;
        for (int i = 0; i < word.length(); i++) {
            char ch = word.charAt(i);

            if (!current.children.containsKey(ch)) {
                current.children.put(ch, new TrieNode());
            }

            current = current.children.get(ch);
        }

        current.isEndOfWord = true;
        current.word = word;
    }

    /**
     * Test driver covering the LeetCode examples and edge cases. The words may be found in any
     * order, so the result and the expected list are both sorted before comparing.
     *
     * @param args unused command-line arguments
     */
    public static void main(String[] args) {
        char[][][] boards = {
                {{'o', 'a', 'a', 'n'}, {'e', 't', 'a', 'e'}, {'i', 'h', 'k', 'r'}, {'i', 'f', 'l', 'v'}}, // Example 1
                {{'a', 'b'}, {'c', 'd'}},  // Example 2: "abcb" would need to reuse b
                {{'a'}},                   // a single cell
                {{'a'}},                   // a single cell can't be used twice
                {{'a', 'a'}},              // found from two cells, returned once
                {{'o', 'a'}, {'a', 'n'}},  // one word is a prefix of another: both found
                {{'a', 'b'}, {'c', 'd'}},  // a path that goes left and up
                {{'a', 'b'}, {'c', 'd'}},  // no word on the board
        };
        String[][] wordLists = {
                {"oath", "pea", "eat", "rain"},
                {"abcb"},
                {"a"},
                {"aa"},
                {"a"},
                {"oa", "oan"},
                {"dcab", "abdc"},
                {"xyz", "ad"},
        };
        String[][] expected = {
                {"eat", "oath"},
                {},
                {"a"},
                {},
                {"a"},
                {"oa", "oan"},
                {"abdc", "dcab"},
                {},
        };

        LC0212_WordSearchII solver = new LC0212_WordSearchII();
        for (int t = 0; t < boards.length; t++) {
            String board = java.util.Arrays.deepToString(boards[t]);
            List<String> result = solver.findWords(boards[t], wordLists[t]);

            List<String> got = new ArrayList<>(result);
            java.util.Collections.sort(got);
            List<String> want = new ArrayList<>(java.util.Arrays.asList(expected[t]));
            java.util.Collections.sort(want);

            System.out.println((got.equals(want) ? "PASS" : "FAIL") + " - board=" + board + ", words="
                    + java.util.Arrays.toString(wordLists[t]) + " (expected " + want + ", got " + got + ")");
        }
    }
}
