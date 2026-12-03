package dsa.tree.binarytree;

import dsa.tree.TreeNode;

/**
 * BinaryTreeMaximumPathSumFromAnyNode
 * 
 * <p>Maximum path sum where a path may start and end at any node (variant of LeetCode 124). Each node returns the best
 * downward path through it while the best bent path (left + node + right) updates a global maximum.
 *
 * <p><b>Complexity:</b> Time O(n), Space O(h).
 * 
 * @author Mohanakrishna, Vanamala Hariprasad
 * @version 1.0
 */
public class BinaryTreeMaximumPathSumFromAnyNode {

    /**
     * Returns the largest sum of node values on any path in the tree. A path is a sequence of
     * connected nodes, each used at most once; it has at least one node and doesn't have to pass
     * through the root.
     *
     * <p>Runs {@link #maxPathSumHelper(TreeNode, int[])} on the root; it keeps the best path sum
     * found so far in {@code result[0]}. That starts at {@code Integer.MIN_VALUE}, not 0, so a tree
     * of only negative values returns its largest single value instead of 0.
     *
     * <p>Time Complexity: O(n) - each node is visited once
     * <p>Space Complexity: O(h) - recursion stack, h = height of the tree
     *
     * @param root root of a non-empty tree
     * @return the maximum path sum
     */
    public int maxPathSum(TreeNode root) {
        int result[] = new int[1];
        result[0] = Integer.MIN_VALUE;

        int pathSum = maxPathSumHelper(root, result);

        return result[0];
    }

    /**
     * Post-order helper. For the subtree at {@code root} it:
     * <ul>
     *   <li>gets the best downward path sum from each child, using 0 when that is negative, which
     *       means leaving that side out;</li>
     *   <li>updates {@code result[0]} with the best path that turns at {@code root}:
     *       {@code root.val + left + right};</li>
     *   <li>returns the best path that starts at {@code root} and goes down one side only:
     *       {@code root.val + max(left, right)}. A parent can only extend a path that doesn't
     *       branch, so it can't use both sides.</li>
     * </ul>
     *
     * <p>Time Complexity: O(size of the subtree)
     *
     * @param root   root of the subtree; {@code null} gives 0
     * @param result one-element array holding the largest path sum found so far
     * @return the largest sum of a downward path that starts at {@code root}
     */
    private int maxPathSumHelper(TreeNode root, int[] result) {
        if (root == null) {
            return 0;
        }

        int left = Math.max(maxPathSumHelper(root.left, result), 0);
        int right = Math.max(maxPathSumHelper(root.right, result), 0);

        result[0] = Math.max(result[0], left + right + root.val);

        // We have a choice to pick the current node and ignore left, right subtree
        return Math.max(root.val, root.val + Math.max(left, right));
    }

    /**
     * Test driver covering the LeetCode examples and edge cases. Each tree is given in LeetCode's
     * level-order form, with {@code null} for a missing child, and built with a queue.
     *
     * @param args unused command-line arguments
     */
    public static void main(String[] args) {
        Integer[][] trees = {
                {1, 2, 3},                                       // Example 1: 2 -> 1 -> 3
                {-10, 9, 20, null, null, 15, 7},                 // Example 2: 15 -> 20 -> 7, skips the root
                {1},                                             // a single node
                {-3},                                            // a single negative node: still one node
                {-2, -1},                                        // all negative: the largest single value
                {2, -1},                                         // a negative child is left out
                {1, -2, 3},                                      // 1 -> 3, the negative side left out
                {5, 4, 8, 11, null, 13, 4, 7, 2, null, null, null, 1}, // 7 -> 11 -> 4 -> 5 -> 8 -> 13
        };
        int[] expected = {6, 42, 1, -3, -1, 2, 4, 48};

        BinaryTreeMaximumPathSumFromAnyNode solver = new BinaryTreeMaximumPathSumFromAnyNode();
        for (int t = 0; t < trees.length; t++) {
            // build the tree from its level-order array
            Integer[] values = trees[t];
            TreeNode root = values.length == 0 || values[0] == null ? null : new TreeNode(values[0]);
            java.util.Queue<TreeNode> queue = new java.util.LinkedList<>();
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

            int result = solver.maxPathSum(root);
            System.out.println((result == expected[t] ? "PASS" : "FAIL") + " - " + java.util.Arrays.toString(values)
                    + " (expected " + expected[t] + ", got " + result + ")");
        }
    }
}
