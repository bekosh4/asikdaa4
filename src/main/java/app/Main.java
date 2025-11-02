package app;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import graph.dagsp.DAGPaths;
import graph.model.Graph;
import graph.scc.SCCFinder;
import graph.topo.TopologicalOrder;

import java.io.File;
import java.io.IOException;
import java.util.*;

public class Main {

    public static void main(String[] args) throws IOException {
        String path = args.length > 0 ? args[0] : "data/tasks.json";
        ObjectMapper mapper = new ObjectMapper();
        JsonNode root = mapper.readTree(new File(path));

        boolean directed = root.get("directed").asBoolean();
        int n = root.get("n").asInt();
        int source = root.has("source") ? root.get("source").asInt() : 0;

        Graph g = new Graph(n, directed);
        for (JsonNode e : root.get("edges")) {
            int u = e.get("u").asInt();
            int v = e.get("v").asInt();
            int w = e.has("w") ? e.get("w").asInt() : 1;
            g.addEdge(u, v, w);
        }

        long t1 = System.nanoTime();
        SCCFinder scc = new SCCFinder(g);
        scc.run();
        var cond = scc.buildCondensation();
        long t2 = System.nanoTime();

        TopologicalOrder topo = new TopologicalOrder();
        var order = topo.kahn(cond.dag);

        DAGPaths dp = new DAGPaths();
        long t3 = System.nanoTime();
        long[] sp = dp.shortestPaths(cond.dag, order, cond.compOf[source]);
        var lp = dp.longestPaths(cond.dag, order, cond.compOf[source]);
        long t4 = System.nanoTime();


        int bestNode = 0;
        long bestVal = Long.MIN_VALUE;
        for (int i = 0; i < lp.dist.length; i++) {
            if (lp.dist[i] > bestVal) {
                bestVal = lp.dist[i];
                bestNode = i;
            }
        }
        List<Integer> critical = lp.reconstructPath(bestNode);

        // build human-friendly components (C1, C2...)
        List<Map<String, Object>> compList = new ArrayList<>();
        for (int i = 0; i < cond.components.size(); i++) {
            Map<String, Object> c = new LinkedHashMap<>();
            c.put("id", "C" + (i + 1));
            c.put("nodes", cond.components.get(i));
            compList.add(c);
        }

        Map<String, Object> out = new LinkedHashMap<>();
        out.put("input_file", path);
        out.put("nodes", n);
        out.put("scc_count", cond.components.size());
        out.put("components", compList);
        out.put("topo_order_components", order);

        Map<String, Object> shortest = new LinkedHashMap<>();
        shortest.put("source_component", cond.compOf[source]);
        shortest.put("distances", sp);
        out.put("dag_shortest_paths", shortest);

        Map<String, Object> longest = new LinkedHashMap<>();
        longest.put("source_component", cond.compOf[source]);
        longest.put("critical_path_components", critical);
        longest.put("critical_path_length", bestVal);
        out.put("dag_longest_paths", longest);

        Map<String, Object> metrics = new LinkedHashMap<>();
        metrics.put("scc_dfs_visits", scc.dfsVisits);
        metrics.put("topo_edges_scanned", topo.edgesScanned);
        metrics.put("dag_relaxations", dp.relaxations);
        metrics.put("time_scc_ns", (t2 - t1));
        metrics.put("time_dagsp_ns", (t4 - t3));
        out.put("metrics", metrics);

        // print as JSON
        System.out.println(mapper.writerWithDefaultPrettyPrinter().writeValueAsString(out));
    }
}
