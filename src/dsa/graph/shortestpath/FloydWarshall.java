package dsa.graph.shortestpath;

import java.util.Arrays;

/**
 * Floyd-Warshall: all-pairs shortest paths
 *
 * <p>Given a directed, weighted graph as an {@code n x n} distance matrix, computes the shortest
 * distance between <b>every</b> pair of nodes. Edge weights may be negative, as long as the graph
 * has no negative cycle. A missing edge is stored as {@link #INF} (10^8).
 *
 * <p><b>Idea:</b> dynamic programming over the set of allowed intermediate nodes. After the
 * round for node {@code via}, {@code dist[i][j]} is the shortest distance from {@code i} to
 * {@code j} that uses only nodes {@code 0..via} as stops in between. Going from round
 * {@code via - 1} to round {@code via} there are two choices for each pair: keep the old
 * distance, or go {@code i -> via -> j}, which costs {@code dist[i][via] + dist[via][j]}. The
 * smaller of the two is kept. After all n rounds every node has been tried as a stop, so each
 * cell holds the true shortest distance. The matrix is updated in place, which is safe because
 * round {@code via} never changes row {@code via} or column {@code via}.
 *
 * <p><b>Complexity:</b> Time O(n^3), from three nested loops over the n nodes. Space O(1) extra,
 * since the input matrix is reused as the result.
 *
 * <p><b>Notes:</b> a pair that cannot be reached keeps the value {@link #INF}. Skipping the
 * {@code INF} cases is what stops {@code INF + INF} (or {@code INF + negative}) from creating a
 * fake path. The diagonal is skipped, so this version assumes there is no negative cycle and does
 * not report one.
 *
 * <p>Example: in [[0,-1,2],[1,0,INF],[3,1,0]] the direct edge 2 -&gt; 0 costs 3, but going
 * 2 -&gt; 1 -&gt; 0 costs 1 + 1 = 2, so {@code dist[2][0]} becomes 2.
 *
 * @author Mohanakrishna, Vanamala Hariprasad
 * @version 1.0
 */
public class FloydWarshall {

    /** Marks "no edge" / "unreachable"; the value used for the missing edges in the test input. */
    private static final int INF = (int) 1e8;

    /**
     * Replaces every cell {@code dist[i][j]} with the shortest distance from node {@code i} to
     * node {@code j}. The matrix is modified in place.
     *
     * <p>Time Complexity: O(n^3) - n rounds over an n x n matrix
     * <p>Space Complexity: O(1) - no extra storage
     *
     * @param dist square matrix where {@code dist[i][j]} is the weight of the edge {@code i -> j}
     *             ({@code 0} on the diagonal, {@link #INF} for no edge); holds the answer after
     *             the call
     */
    public void floydWarshall(int[][] dist) {
        int n = dist.length;

        // each round allows one more node, via, to be used as a stop between i and j
        for (int via = 0; via < n; via++) {
            for (int i = 0; i < n; i++) {
                for (int j = 0; j < n; j++) {
                    // skip the diagonal, and any route that needs a missing edge
                    if (i == j || (dist[i][via] == INF || dist[via][j] == INF)) {
                        continue;
                    }

                    // keep the old distance, or go through via if that is shorter
                    dist[i][j] = Math.min(dist[i][j], dist[i][via] + dist[via][j]);
                }
            }
        }

        /*for (int i = 0; i < n; i++) {
            if (dist[i][i] < 0) {
                // Negative cycle
            }
        }*/
    }

    /**
     * Test driver covering the examples and edge cases. {@code INF} stands for the "no edge"
     * value, which appears as 10^8 in the problem statement.
     *
     * @param args unused command-line arguments
     */
    public static void main(String[] args) {
        int[][][] inputs = {
                // Example 1: five nodes, some routes only exist through other nodes
                {{0, 4, INF, 5, INF}, {INF, 0, 1, INF, 6}, {2, INF, 0, 3, INF}, {INF, INF, 1, 0, 2}, {1, INF, INF, 4, 0}},
                // Example 2: a negative edge (0 -> 1 costs -1)
                {{0, -1, 2}, {1, 0, INF}, {3, 1, 0}},
                // a single node
                {{0}},
                // two nodes with no edge between them: both stay unreachable
                {{0, INF}, {INF, 0}},
                // a one-way chain: later nodes cannot reach earlier ones
                {{0, 1, INF}, {INF, 0, 2}, {INF, INF, 0}},
                // a long way round beats the direct edge: 0 -> 1 -> 2 -> 3 costs 3, not 10
                {{0, 1, INF, 10}, {INF, 0, 1, INF}, {INF, INF, 0, 1}, {INF, INF, INF, 0}},
        };
        int[][][] expected = {
                {{0, 4, 5, 5, 7}, {3, 0, 1, 4, 6}, {2, 6, 0, 3, 5}, {3, 7, 1, 0, 2}, {1, 5, 5, 4, 0}},
                {{0, -1, 2}, {1, 0, 3}, {2, 1, 0}},
                {{0}},
                {{0, INF}, {INF, 0}},
                {{0, 1, 3}, {INF, 0, 2}, {INF, INF, 0}},
                {{0, 1, 2, 3}, {INF, 0, 1, 2}, {INF, INF, 0, 1}, {INF, INF, INF, 0}},
        };

        FloydWarshall solver = new FloydWarshall();
        for (int t = 0; t < inputs.length; t++) {
            String before = Arrays.deepToString(inputs[t]);
            solver.floydWarshall(inputs[t]);

            boolean pass = Arrays.deepEquals(inputs[t], expected[t]);
            System.out.println((pass ? "PASS" : "FAIL") + " - " + before.replace(String.valueOf(INF), "INF")
                    + "\n       expected " + Arrays.deepToString(expected[t]).replace(String.valueOf(INF), "INF")
                    + "\n       got      " + Arrays.deepToString(inputs[t]).replace(String.valueOf(INF), "INF"));
        }
    }
}
