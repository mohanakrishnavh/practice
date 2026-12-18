package dsa.graph.stronglyconnectedcomponents;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Stack;

/**
 * Count Strongly Connected Components (SCC) using Kosaraju's Algorithm.
 *
 * <p>In a directed graph, a strongly connected component is a maximal set of vertices in
 * which every vertex can reach every other vertex. Given the graph as an adjacency list,
 * count its strongly connected components.
 *
 * <p>Kosaraju's algorithm runs in three steps:
 * <ol>
 *   <li><b>Order by finish time:</b> run a DFS over the whole graph and push each vertex onto
 *       a stack when all of its neighbours are done. The vertex on top of the stack finishes
 *       last, so it belongs to a component with no incoming edges from the others
 *       (a "source" component in the condensation DAG).</li>
 *   <li><b>Reverse every edge:</b> build the transpose graph. Reversing edges keeps each SCC
 *       strongly connected internally, but turns the edges between different SCCs around,
 *       so a DFS can no longer leave a component through them.</li>
 *   <li><b>DFS in stack order on the transpose:</b> pop vertices from the stack; every
 *       unvisited vertex starts a DFS that reaches exactly its own SCC and nothing else.
 *       Each such DFS is one component.</li>
 * </ol>
 *
 * <p>Example: For adj = [[1], [2], [0, 3], [4], [3, 5], []], the SCCs are {0, 1, 2},
 * {3, 4} and {5}, so the answer is 3.
 *
 * <p>Note: the DFS is recursive, so a very deep graph (for example a single path of
 * hundreds of thousands of vertices) can overflow the call stack.
 *
 * @author Mohanakrishna, Vanamala Hariprasad
 * @version 1.0
 */
public class CountStronglyConnectedComponents {

    /**
     * Counts the strongly connected components of a directed graph.
     *
     * <p>Time Complexity: O(V + E) - Two DFS passes plus building the transpose graph,
     * each touching every vertex and edge once
     * <p>Space Complexity: O(V + E) - Transpose graph, visited array and finish-time stack,
     * plus O(V) recursion depth
     *
     * @param adjList adjacency list where {@code adjList.get(u)} holds the vertices u points to;
     *                vertices are numbered 0 to adjList.size() - 1
     * @return number of strongly connected components; 0 for a graph with no vertices
     */
    public int countSCC(List<List<Integer>> adjList) {
        // Step 1: Sort according to the finish time
        int v = adjList.size();
        boolean[] visited = new boolean[v];
        Stack<Integer> stack = new Stack<>();
        for (int i = 0; i < v; i++) {
            if (!visited[i]) {
                dfs(i, adjList, visited, stack);
            }
        }

        // Step 2: Reverse the edges
        List<List<Integer>> adjListT = new ArrayList<>();
        for (int i = 0; i < v; i++) {
            adjListT.add(new ArrayList<>());
        }

        for (int i = 0; i < v; i++) {
            for (Integer adj: adjList.get(i)) {
                adjListT.get(adj).add(i);
            }
        }

        // Step 3: Count the strongly connected components
        // Each DFS on the transpose graph, started in decreasing finish time, covers one SCC
        Arrays.fill(visited, false);
        int scc = 0;
        while(!stack.isEmpty()) {
            int node = stack.pop();
            if(!visited[node]) {
                dfs(node, adjListT, visited);
                scc++;
            }
        }

        return scc;
    }

    /**
     * DFS that pushes a vertex onto the stack after all of its neighbours are finished
     * (Step 1: records the finish order).
     *
     * @param v current vertex
     * @param adjList adjacency list of the graph
     * @param visited visited flags, updated as vertices are discovered
     * @param stack receives vertices in increasing order of finish time
     */
    private void dfs(int v, List<List<Integer>> adjList, boolean[] visited, Stack<Integer> stack) {
        visited[v] = true;
        for (Integer adj : adjList.get(v)) {
            if(!visited[adj]) {
                dfs(adj, adjList, visited, stack);
            }
        }

        // Pushed after the whole subtree is explored, so later finishers end up on top
        stack.push(v);
    }

    /**
     * Plain DFS that marks every vertex reachable from v (Step 3: marks one whole SCC
     * when run on the transpose graph).
     *
     * @param v current vertex
     * @param adjList adjacency list of the graph
     * @param visited visited flags, updated as vertices are discovered
     */
    private void dfs(int v, List<List<Integer>> adjList, boolean[] visited) {
        visited[v] = true;
        for (Integer adj : adjList.get(v)) {
            if(!visited[adj]) {
                dfs(adj, adjList, visited);
            }
        }
    }

    /**
     * Converts an array-of-arrays adjacency representation into a list-based one (test helper).
     *
     * <p>Time Complexity: O(V + E)
     * <p>Space Complexity: O(V + E)
     *
     * @param adj adjacency array where adj[u] lists the vertices u points to
     * @return equivalent adjacency list
     */
    private static List<List<Integer>> toAdjList(int[][] adj) {
        List<List<Integer>> list = new ArrayList<>();
        for (int[] neighbours : adj) {
            List<Integer> row = new ArrayList<>();
            for (int w : neighbours) {
                row.add(w);
            }
            list.add(row);
        }

        return list;
    }

    /**
     * Runs the solution on sample graphs and checks each against the expected SCC count.
     *
     * @param args command-line arguments (not used)
     */
    public static void main(String[] args) {
        int[][][] graphs = {
                {{1}, {2}, {0, 3}, {4}, {3, 5}, {}},        // {0,1,2}, {3,4}, {5}
                {{1}, {2}, {0}},                            // one cycle: a single SCC
                {{1}, {2}, {}},                             // a path: every vertex is its own SCC
                {{}, {}, {}, {}},                           // no edges: every vertex is its own SCC
                {},                                         // no vertices
                {{}},                                       // a single vertex
                {{0}},                                      // a single vertex with a self-loop
                {{1}, {0}, {3}, {2}},                       // two disconnected 2-cycles
                {{1}, {0, 2}, {3}, {2}},                    // two 2-cycles joined by a one-way edge
                {{1, 2}, {3}, {3}, {}},                     // a DAG (diamond): all singletons
                {{1}, {2}, {3}, {0}},                       // a 4-cycle
                {{1}, {2}, {0, 3}, {4}, {5}, {3}},          // {0,1,2} then the cycle {3,4,5}
        };
        int[] expected = {3, 1, 3, 4, 0, 1, 1, 2, 2, 4, 1, 2};

        CountStronglyConnectedComponents solver = new CountStronglyConnectedComponents();
        for (int t = 0; t < graphs.length; t++) {
            int actual = solver.countSCC(toAdjList(graphs[t]));
            System.out.println((actual == expected[t] ? "PASS" : "FAIL") + " - " + Arrays.deepToString(graphs[t])
                    + " (expected " + expected[t] + ", actual " + actual + ")");
        }
    }
}
