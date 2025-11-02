package graph.dagsp;

import graph.model.Graph;

import java.util.*;

public class DAGPaths {

    public int relaxations = 0;

    /**
     * Single-source shortest paths on DAG.
     * @param dag condensation DAG
     * @param topo topological order of dag
     * @param source source component
     * @return dist[]
     */
    public long[] shortestPaths(Graph dag, List<Integer> topo, int source) {
        int n = dag.size();
        long[] dist = new long[n];
        Arrays.fill(dist, Long.MAX_VALUE / 4);
        dist[source] = 0;

        for (int u : topo) {
            if (dist[u] == Long.MAX_VALUE / 4) continue;
            for (Graph.Edge e : dag.getAdj().get(u)) {
                long nd = dist[u] + e.weight;
                if (nd < dist[e.to]) {
                    dist[e.to] = nd;
                    relaxations++;
                }
            }
        }
        return dist;
    }

    /**
     * Longest path in DAG via DP on topo order.
     * @param dag condensation DAG
     * @param topo topological order
     * @param source source component
     * @return pair (dist[], parent[])
     */
    public Result longestPaths(Graph dag, List<Integer> topo, int source) {
        int n = dag.size();
        long[] dp = new long[n];
        int[] parent = new int[n];
        Arrays.fill(dp, Long.MIN_VALUE / 4);
        Arrays.fill(parent, -1);
        dp[source] = 0;

        for (int u : topo) {
            if (dp[u] == Long.MIN_VALUE / 4) continue;
            for (Graph.Edge e : dag.getAdj().get(u)) {
                long cand = dp[u] + e.weight;
                if (cand > dp[e.to]) {
                    dp[e.to] = cand;
                    parent[e.to] = u;
                }
            }
        }

        return new Result(dp, parent);
    }

    public static class Result {
        public final long[] dist;
        public final int[] parent;
        public Result(long[] dist, int[] parent) {
            this.dist = dist;
            this.parent = parent;
        }

        public List<Integer> reconstructPath(int target) {
            List<Integer> path = new ArrayList<>();
            int cur = target;
            while (cur != -1) {
                path.add(cur);
                cur = parent[cur];
            }
            Collections.reverse(path);
            return path;
        }
    }
}
