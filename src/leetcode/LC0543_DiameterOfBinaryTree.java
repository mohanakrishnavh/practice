package leetcode;

import dsa.tree.TreeNode;

import java.util.LinkedList;
import java.util.Queue;

/**
 * LeetCode Problem 543: Diameter of Binary Tree
 * Difficulty: Easy
 *
 * <p>Given the {@code root} of a binary tree, return the length of the diameter of the tree.
 * The diameter of a binary tree is the length of the longest path between any two nodes in a
 * tree. This path may or may not pass through the root. The length of a path between two nodes
 * is represented by the number of edges between them.
 *
 * <p>Example 1:
 * <pre>
 * Input: root = [1,2,3,4,5]
 * Output: 3
 * Explanation: 3 is the length of the path [4,2,1,3] or [5,2,1,3].
 * </pre>
 *
 * <p>Example 2:
 * <pre>
 * Input: root = [1,2]
 * Output: 1
 * </pre>
 *
 * <p>Constraints: the number of nodes is in the range {@code [1, 10^4]},
 * {@code -100 <= Node.val <= 100}.
 *
 * <p><b>Idea:</b> the longest path that turns at a node has
 * {@code height(left) + height(right)} edges. One post-order pass computes each node's height
 * and keeps the largest such sum.
 *
 * <p>Time complexity: O(n). Space complexity: O(h).
 *
 * @author Mohanakrishna, Vanamala Hariprasad
 * @version 1.0
 * @see dsa.tree.binarytree.Diameter
 */
public class LC0543_DiameterOfBinaryTree {

    /**
     * Returns the diameter of the tree: the number of edges on the longest path between any two
     * nodes.
     *
     * <p>Runs {@link #height(TreeNode, int[])} on the root; while computing heights it keeps the
     * best {@code left + right} in {@code result[0]}. A one-element array is used so the
     * recursive calls can update the same value.
     *
     * <p>Time Complexity: O(n) - each node is visited once
     * <p>Space Complexity: O(h) - recursion stack, h = height of the tree
     *
     * @param root root of the tree; may be {@code null}
     * @return the diameter in edges; 0 for an empty tree or a single node
     */
    public int diameterOfBinaryTree(TreeNode root) {
        int[] result = new int[1];
        int height = height(root, result);

        return result[0];
    }

    /**
     * Post-order helper: returns the height of {@code root}, counted in nodes (0 for
     * {@code null}), and updates {@code result[0]} with the longest path that turns at
     * {@code root}, which is {@code left + right} edges.
     *
     * <p>Time Complexity: O(size of the subtree)
     *
     * @param root   root of the subtree; may be {@code null}
     * @param result one-element array holding the largest diameter found so far
     * @return the number of nodes on the longest downward path from {@code root}
     */
    private int height(TreeNode root, int[] result) {
        if(root == null) {
            return 0;
        }

        int left = height(root.left, result);
        int right = height(root.right, result);

        result[0] = Math.max(result[0], left + right);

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
                {1, 2, 3, 4, 5},                             // Example 1: 4-2-1-3 or 5-2-1-3
                {1, 2},                                      // Example 2
                {},                                          // empty tree
                {1},                                         // a single node: no edges
                {1, null, 2},                                // one right child
                {1, 2, null, 3, null, 4},                    // left-skewed chain of 4 nodes
                {1, 2, 3, 4, 5, 6, 7},                       // perfect tree: leaf-to-leaf through the root
                {1, 2, null, 3, 4, 5, null, null, 6},        // longest path 5-3-2-4-6 skips the root
        };
        int[] expected = {3, 1, 0, 0, 1, 3, 4, 4};

        LC0543_DiameterOfBinaryTree solver = new LC0543_DiameterOfBinaryTree();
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

            int result = solver.diameterOfBinaryTree(root);
            System.out.println((result == expected[t] ? "PASS" : "FAIL") + " - " + java.util.Arrays.toString(values)
                    + " (expected " + expected[t] + ", got " + result + ")");
        }
    }
}
