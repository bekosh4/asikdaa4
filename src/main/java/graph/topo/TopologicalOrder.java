package graph.topo;

import graph.model.Graph;

import java.util.*;

public class TopologicalOrder {

    public int edgesScanned = 0;

    public List<Integer> kahn(Graph dag) {
        int n = dag.size();
        int[] indeg = new int[n];
        for (int u = 0; u < n; u++) {
            for (Graph.Edge e : dag.getAdj().get(u)) {
                indeg[e.to]++;
            }
        }
        Deque<Integer> q = new ArrayDeque<>();
        for (int i = 0; i < n; i++) {
            if (indeg[i] == 0) q.add(i);
        }
        List<Integer> order = new ArrayList<>();
        while (!q.isEmpty()) {
            int u = q.remove();
            order.add(u);
            for (Graph.Edge e : dag.getAdj().get(u)) {
                edgesScanned++;
                indeg[e.to]--;
                if (indeg[e.to] == 0) {
                    q.add(e.to);
                }
            }
        }
        if (order.size() != n) {
            throw new IllegalStateException("Condensation graph must be DAG, but topo sort failed");
        }
        return order;
    }
}
