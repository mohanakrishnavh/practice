package dsa.trie.problems;

import java.util.HashMap;
import java.util.Map;
import java.util.List;
import java.util.ArrayList;

/**
 * Word Search II (LeetCode 212)
 *
 * <p>Given an {@code m x n} board of letters and a list of words, return every word that can be
 * spelled on the board. A word is spelled by a path of cells where each cell is next to the
 * previous one horizontally or vertically, and no cell is used twice in the same word. Each found
 * word is returned once, in any order.
 *
 * <p><b>Idea:</b> searching the board once per word repeats the same work for words that share a
 * prefix. Instead, put all the words in a trie and run one DFS from every cell that walks the
 * board and the trie together:
 * <ul>
 *   <li>the DFS stops as soon as the letters so far aren't a prefix of any word, which prunes most
 *       paths early;</li>
 *   <li>a trie node that ends a word stores the word itself, so a match can be added to the result
 *       directly, without rebuilding the string from the path;</li>
 *   <li>after a word is found, its end mark is cleared so the same word isn't added again from
 *       another path;</li>
 *   <li>a cell in the current path is marked {@code '#'} so it can't be reused, and restored when
 *       the DFS backtracks.</li>
 * </ul>
 *
 * <p>Time complexity: O(W * L) to build the trie, plus O(m * n * 4 * 3^(L - 1)) for the search,
 * where W is the number of words and L the length of the longest word. From each start cell the
 * first step has 4 directions and every later step at most 3, since the cell just left is marked.
 * The trie pruning makes the search much faster in practice. Space complexity: O(W * L) for the
 * trie, plus O(L) for the recursion stack.
 *
 * <p>Example: on the 4 x 4 board in Example 1, "oath" goes o(0,0) -&gt; a(0,1) -&gt; t(1,1)
 * -&gt; h(2,1), and "eat" goes e(1,3) -&gt; a(1,2) -&gt; t(1,1). "pea" has no p on the board,
 * and "rain" has no path.
 *
 * @author Mohanakrishna, Vanamala Hariprasad
 * @version 1.0
 * @see dsa.trie.Trie
 * @see leetcode.LC0212_WordSearchII
 */
public class WordSearchII {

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

        WordSearchII solver = new WordSearchII();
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
