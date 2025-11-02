package graph.scc;

import graph.model.Graph;

import java.util.*;

public class SCCFinder {

    private final Graph g;
    private int time = 0;
    private final int[] disc;
    private final int[] low;
    private final boolean[] inStack;
    private final Deque<Integer> stack = new ArrayDeque<>();
    private final List<List<Integer>> components = new ArrayList<>();
    public int dfsVisits = 0;

    public SCCFinder(Graph g) {
        this.g = g;
        int n = g.size();
        disc = new int[n];
        low = new int[n];
        inStack = new boolean[n];
        Arrays.fill(disc, -1);
        Arrays.fill(low, -1);
    }

    public List<List<Integer>> run() {
        for (int i = 0; i < g.size(); i++) {
            if (disc[i] == -1) {
                dfs(i);
            }
        }
        return components;
    }

    private void dfs(int u) {
        dfsVisits++;
        disc[u] = low[u] = time++;
        stack.push(u);
        inStack[u] = true;

        for (Graph.Edge e : g.getAdj().get(u)) {
            int v = e.to;
            if (disc[v] == -1) {
                dfs(v);
                low[u] = Math.min(low[u], low[v]);
            } else if (inStack[v]) {
                low[u] = Math.min(low[u], disc[v]);
            }
        }

        // root of SCC
        if (low[u] == disc[u]) {
            List<Integer> comp = new ArrayList<>();
            while (true) {
                int v = stack.pop();
                inStack[v] = false;
                comp.add(v);
                if (v == u) break;
            }
            components.add(comp);
        }
    }

    /**
     * Build condensation DAG.
     * @return new graph where each node = SCC component
     */
    public CondensationResult buildCondensation() {
        // ensure run
        if (components.isEmpty()) {
            run();
        }
        int compCount = components.size();

        // map original -> compId
        int[] compOf = new int[g.size()];
        for (int i = 0; i < components.size(); i++) {
            for (int v : components.get(i)) {
                compOf[v] = i;
            }
        }

        Graph dag = new Graph(compCount, true);
        // to avoid parallel edges
        Set<Long> used = new HashSet<>();

        for (int u = 0; u < g.size(); u++) {
            for (Graph.Edge e : g.getAdj().get(u)) {
                int v = e.to;
                int cu = compOf[u];
                int cv = compOf[v];
                if (cu != cv) {
                    long key = (((long) cu) << 32) | (cv & 0xffffffffL);
                    if (!used.contains(key)) {
                        dag.addEdge(cu, cv, e.weight); // weight can be arbitrary here
                        used.add(key);
                    }
                }
            }
        }

        return new CondensationResult(dag, compOf, components);
    }

    public static class CondensationResult {
        public final Graph dag;
        public final int[] compOf;
        public final List<List<Integer>> components;

        public CondensationResult(Graph dag, int[] compOf, List<List<Integer>> components) {
            this.dag = dag;
            this.compOf = compOf;
            this.components = components;
        }
    }
}
