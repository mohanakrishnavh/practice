package dsa.tree.binarytree;

import dsa.tree.TreeNode;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

/**
 * Binary Tree Zigzag Level Order Traversal (LeetCode 103)
 *
 * <p>Returns the node values level by level, with the direction alternating on every level: the
 * first level is read left to right, the second right to left, the third left to right again,
 * and so on.
 *
 * <p><b>Idea:</b> run a normal breadth-first (level-order) traversal with a queue, so the nodes
 * of each level are always dequeued left to right and their children are always enqueued left
 * then right. The zigzag is applied only when a value is stored: on a left-to-right level it is
 * appended to the end of the level's list, and on a right-to-left level it is inserted at the
 * front. A boolean flag flips after each level. This avoids reversing each list afterwards, and
 * the queue order never has to change.
 *
 * <p><b>Complexity:</b> Time O(n), since each node is enqueued, dequeued and stored once. The
 * level lists are {@link LinkedList}s so that inserting at the front is O(1); with an
 * {@link ArrayList} it would cost O(k) per insert for a level of k nodes. Space O(n) for the
 * result, and the queue holds at most one level (up to about n/2 nodes).
 *
 * <p>Example: in [3,9,20,null,null,15,7] the levels are [3], [9,20] and [15,7]. The middle level
 * is stored right to left, so the answer is [[3],[20,9],[15,7]].
 *
 * @author Mohanakrishna, Vanamala Hariprasad
 * @version 1.0
 */
public class ZigzagLevelOrderTraversal {

    /**
     * Returns the zigzag level-order traversal of the tree: values grouped by level, with the
     * direction alternating each level (left to right first).
     *
     * <p>Time Complexity: O(n) - each node is visited once
     * <p>Space Complexity: O(n) - the result plus the queue
     *
     * @param root root of the tree; may be {@code null}
     * @return the values grouped by level in zigzag order; an empty list for an empty tree
     */
    public List<List<Integer>> zigzagLevelOrder(TreeNode root) {
        List<List<Integer>> traversal = new ArrayList<>();
        if (root == null) {
            return traversal;
        }

        // direction of the level being built; flips after every level
        boolean isLeftToRight = true;

        Queue<TreeNode> q = new LinkedList<>();
        q.offer(root);
        while (!q.isEmpty()) {
            // the queue holds exactly one level at this point, so fix its size before the loop
            int size = q.size();
            List<Integer> level = new LinkedList<>();
            for (int i = 0; i < size; i++) {
                TreeNode node = q.poll();

                // children are always queued left then right, whatever the direction
                if (node.left != null) {
                    q.offer(node.left);
                }

                if (node.right != null) {
                    q.offer(node.right);
                }

                // the direction only decides where the value goes in the level's list
                if (isLeftToRight) {
                    level.addLast(node.val);
                } else {
                    level.addFirst(node.val);
                }
            }

            traversal.add(level);
            isLeftToRight = !isLeftToRight;
        }

        return traversal;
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
     * Test driver covering the LeetCode examples and edge cases. Each tree is given in LeetCode's
     * level-order form, with {@code null} for a missing child.
     *
     * @param args unused command-line arguments
     */
    public static void main(String[] args) {
        Integer[][] trees = {
                {3, 9, 20, null, null, 15, 7},               // Example 1
                {1},                                         // Example 2: a single node
                {},                                          // Example 3: empty tree
                {1, 2, 3, 4, 5, 6, 7},                       // perfect tree: three levels, L-R, R-L, L-R
                {1, 2, null, 3, null, 4},                    // left-skewed chain: one value per level
                {1, null, 2, null, 3},                       // right-skewed chain: one value per level
                {1, 2, 3, 4, null, null, 5},                 // gaps: the levels have different widths
                {1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13, 14, 15}, // four levels: the last is L-R again
        };
        String[] expected = {
                "[[3], [20, 9], [15, 7]]",
                "[[1]]",
                "[]",
                "[[1], [3, 2], [4, 5, 6, 7]]",
                "[[1], [2], [3], [4]]",
                "[[1], [2], [3]]",
                "[[1], [3, 2], [4, 5]]",
                "[[1], [3, 2], [4, 5, 6, 7], [15, 14, 13, 12, 11, 10, 9, 8]]",
        };

        ZigzagLevelOrderTraversal solver = new ZigzagLevelOrderTraversal();
        for (int t = 0; t < trees.length; t++) {
            String result = solver.zigzagLevelOrder(build(trees[t])).toString();
            System.out.println((result.equals(expected[t]) ? "PASS" : "FAIL") + " - " + java.util.Arrays.toString(trees[t])
                    + " (expected " + expected[t] + ", got " + result + ")");
        }
    }
}
