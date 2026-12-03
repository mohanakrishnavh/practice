package dsa.tree.binarytree;

import dsa.tree.TreeNode;

import java.util.LinkedList;
import java.util.Queue;

/**
 * Balanced Binary Tree (LeetCode 110)
 *
 * <p>A binary tree is <b>height-balanced</b> if, at every node, the heights of the left and right
 * subtrees differ by at most 1. An empty tree is balanced.
 *
 * <p><b>Idea:</b> a naive solution computes the height of both subtrees at every node, which
 * repeats work and costs O(n^2) on a skewed tree. Instead, one post-order pass does both jobs:
 * the helper {@link #height(TreeNode)} returns the node's height (counted in nodes), or the
 * sentinel {@code -1} as soon as any subtree is unbalanced. A {@code -1} from either child is
 * passed straight up, so the recursion stops doing useful work the moment a violation is found.
 * The tree is balanced exactly when the root's result is not {@code -1}.
 *
 * <p><b>Complexity:</b> Time O(n), since each node is visited once. Space O(h) for the recursion
 * stack, where h is the tree's height: O(log n) when balanced, O(n) when skewed.
 *
 * <p>Example: [1,2,2,3,3,null,null,4,4] is not balanced. The left child of the root has a left
 * subtree of height 3 and a right subtree of height 1, so the heights differ by 2 there.
 *
 * @author Mohanakrishna, Vanamala Hariprasad
 * @version 1.0
 */
public class BalancedBinaryTree {

    /**
     * Returns whether the tree is height-balanced.
     *
     * <p>Delegates to {@link #height(TreeNode)}, which signals an imbalance with {@code -1}.
     *
     * <p>Time Complexity: O(n) - each node is visited once
     * <p>Space Complexity: O(h) - recursion stack, h = height of the tree
     *
     * @param root root of the tree; may be {@code null}
     * @return {@code true} if every node's subtree heights differ by at most 1 (also for an
     *         empty tree)
     */
    public boolean isBalanced(TreeNode root) {
        return height(root) != -1;
    }

    /**
     * Post-order helper: returns the height of {@code root}, counted in nodes (0 for
     * {@code null}), or {@code -1} if the subtree rooted here is not balanced.
     *
     * <p>Each child is checked right after it is computed, so an imbalance found in the left
     * subtree skips the right subtree altogether.
     *
     * <p>Time Complexity: O(size of the subtree)
     *
     * @param root root of the subtree; may be {@code null}
     * @return the height of the subtree in nodes, or {@code -1} if it is unbalanced
     */
    private int height(TreeNode root) {
        if (root == null) {
            return 0;
        }

        int left = height(root.left);
        if (left == -1) {
            return -1;
        }

        int right = height(root.right);
        if (right == -1) {
            return -1;
        }

        // this node is unbalanced if its two subtrees differ in height by more than 1
        if (Math.abs(left - right) > 1) {
            return -1;
        }

        return 1 + Math.max(left, right);
    }

    /**
     * Test driver covering the LeetCode examples and edge cases. Each tree is given in LeetCode's
     * level-order form, with {@code null} for a missing child, and built with a queue.
     *
     * @param args unused command-line arguments
     */
    public static void main(String[] args) {
        Integer[][] trees = {
                {3, 9, 20, null, null, 15, 7},               // Example 1: balanced
                {1, 2, 2, 3, 3, null, null, 4, 4},           // Example 2: left side is too deep
                {},                                          // Example 3: empty tree
                {1},                                         // a single node
                {1, 2},                                      // heights 1 and 0: still balanced
                {1, 2, null, 3},                             // left-skewed chain: heights 2 and 0
                {1, 2, 3, 4, 5, 6, 7},                       // perfect tree
                {1, 2, 2, 3, null, null, 3, 4, null, null, 4}, // unbalanced deep inside both sides
        };
        boolean[] expected = {true, false, true, true, true, false, true, false};

        BalancedBinaryTree solver = new BalancedBinaryTree();
        for (int t = 0; t < trees.length; t++) {
            // build the tree from its level-order array
            Integer[] values = trees[t];
            TreeNode root = values.length == 0 || values[0] == null ? null : new TreeNode(values[0]);
            Queue<TreeNode> queue = new LinkedList<>();
            if (root != null) queue.add(root);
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

            boolean result = solver.isBalanced(root);
            System.out.println((result == expected[t] ? "PASS" : "FAIL") + " - " + java.util.Arrays.toString(values)
                    + " (expected " + expected[t] + ", got " + result + ")");
        }
    }
}
