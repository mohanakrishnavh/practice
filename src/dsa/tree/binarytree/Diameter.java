package dsa.tree.binarytree;

import dsa.tree.TreeNode;

import java.util.LinkedList;
import java.util.Queue;

/**
 * Diameter of a Binary Tree (LeetCode 543)
 *
 * <p>The diameter of a binary tree is the length of the longest path between any two nodes,
 * counted in <b>edges</b>. The path may or may not pass through the root.
 *
 * <p><b>Idea:</b> every path has one highest node, where it turns from the left subtree to the
 * right one. The longest path that turns at a node {@code x} goes down to the deepest node on
 * each side, so its length is {@code height(x.left) + height(x.right)}, where height counts the
 * nodes on the longest downward path (0 for an empty tree). One post-order pass computes every
 * node's height from its children's heights and, at the same time, keeps the largest
 * {@code left + right} seen. That maximum is the diameter.
 *
 * <p><b>Complexity:</b> Time O(n), since each node is visited once. Space O(h) for the recursion
 * stack, where h is the tree's height: O(log n) when balanced, O(n) when skewed.
 *
 * <p>Example: in [1,2,3,4,5] the longest path is 4 -&gt; 2 -&gt; 1 -&gt; 3 (or 5 -&gt; 2 -&gt; 1
 * -&gt; 3), which has 3 edges. It turns at the root, where the left height is 2 and the right
 * height is 1.
 *
 * @author Mohanakrishna, Vanamala Hariprasad
 * @version 1.0
 * @see leetcode.LC0543_DiameterOfBinaryTree
 */
public class Diameter {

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

        Diameter solver = new Diameter();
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
