package dsa.tree.binarytree;

import dsa.tree.TreeNode;

import java.util.LinkedList;
import java.util.Queue;

/**
 * Same Tree (LeetCode 100)
 *
 * <p>Two binary trees are the same if they have the same <b>structure</b> and every pair of
 * corresponding nodes holds the same value.
 *
 * <p><b>Idea:</b> compare the two trees node by node with a recursive pre-order walk. At each
 * pair of nodes there are three cases:
 * <ul>
 *   <li>both are {@code null}: this branch matches;</li>
 *   <li>only one is {@code null}, or the values differ: the trees differ;</li>
 *   <li>otherwise the pair matches, and the left subtrees and the right subtrees must match too.</li>
 * </ul>
 * The {@code &&} chain stops at the first mismatch, so the rest of the trees is never visited.
 *
 * <p><b>Complexity:</b> Time O(min(n, m)) for trees of n and m nodes, since the walk stops at the
 * first mismatch and can never go deeper than the smaller tree. Space O(h) for the recursion
 * stack, where h is the smaller tree's height: O(log n) when balanced, O(n) when skewed.
 *
 * <p>Example: [1,2,1] and [1,1,2] have the same shape and the same values, but the values sit in
 * different places (2 is on the left in the first tree and on the right in the second), so they
 * are not the same tree.
 *
 * @author Mohanakrishna, Vanamala Hariprasad
 * @version 1.0
 */
public class SameTree {

    /**
     * Returns whether the two trees have the same structure and the same node values.
     *
     * <p>Time Complexity: O(min(n, m)) - stops at the first mismatch
     * <p>Space Complexity: O(h) - recursion stack, h = height of the smaller tree
     *
     * @param p root of the first tree; may be {@code null}
     * @param q root of the second tree; may be {@code null}
     * @return {@code true} if the trees are identical; two empty trees are identical
     */
    public boolean isSameTree(TreeNode p, TreeNode q) {
        // both branches ended together: they match
        if (p == null && q == null) {
            return true;
        }

        // one branch ended before the other, or the values differ: they do not match
        if (p == null || q == null || p.val != q.val) {
            return false;
        }

        return isSameTree(p.left, q.left) && isSameTree(p.right, q.right);
    }

    /**
     * Builds a tree from LeetCode's level-order form, with {@code null} for a missing child.
     *
     * <p>Time Complexity: O(n)
     *
     * @param values level-order values; an empty array (or a leading {@code null}) gives an
     *               empty tree
     * @return the root of the tree, or {@code null} for an empty tree
     */
    private static TreeNode build(Integer[] values) {
        if (values.length == 0 || values[0] == null) {
            return null;
        }

        TreeNode root = new TreeNode(values[0]);
        Queue<TreeNode> queue = new LinkedList<>();
        queue.add(root);
        int i = 1;
        while (!queue.isEmpty() && i < values.length) {
            TreeNode node = queue.poll();
            if (i < values.length && values[i] != null) {
                node.left = new TreeNode(values[i]);
                queue.add(node.left);
            }
            i++;
            if (i < values.length && values[i] != null) {
                node.right = new TreeNode(values[i]);
                queue.add(node.right);
            }
            i++;
        }
        return root;
    }

    /**
     * Test driver covering the LeetCode examples and edge cases. Each pair of trees is given in
     * LeetCode's level-order form, with {@code null} for a missing child.
     *
     * @param args unused command-line arguments
     */
    public static void main(String[] args) {
        Integer[][][] pairs = {
                {{1, 2, 3}, {1, 2, 3}},                      // Example 1: identical
                {{1, 2}, {1, null, 2}},                      // Example 2: same values, different structure
                {{1, 2, 1}, {1, 1, 2}},                      // Example 3: same shape, values swapped
                {{}, {}},                                    // two empty trees
                {{1}, {}},                                   // one empty tree
                {{1}, {2}},                                  // single nodes with different values
                {{1, 2, 3, 4, 5, 6, 7}, {1, 2, 3, 4, 5, 6, 7}}, // identical perfect trees
                {{1, 2, 3, 4, 5, 6, 7}, {1, 2, 3, 4, 5, 6, 8}}, // differ only in the last leaf
        };
        boolean[] expected = {true, false, false, true, false, false, true, false};

        SameTree solver = new SameTree();
        for (int t = 0; t < pairs.length; t++) {
            TreeNode p = build(pairs[t][0]);
            TreeNode q = build(pairs[t][1]);

            boolean result = solver.isSameTree(p, q);
            System.out.println((result == expected[t] ? "PASS" : "FAIL") + " - p=" + java.util.Arrays.toString(pairs[t][0])
                    + ", q=" + java.util.Arrays.toString(pairs[t][1])
                    + " (expected " + expected[t] + ", got " + result + ")");
        }
    }
}
