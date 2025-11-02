# Smart Service Orchestrator – Assignment 4  
**Course:** Design & Analysis of Algorithms  
**Student:** Bekob Asikdaa (Team asikdaa4)  
**IDE:** IntelliJ IDEA 2024.3  
**Build System:** Maven  
**Language Level:** Java 17  

---

## 🎯 Goal and Context
This assignment unifies two advanced graph topics in one practical scenario —  
**Smart City / Smart Campus Scheduling.**

The objective was to:
1. Detect and compress **Strongly Connected Components (SCC)**.  
2. Build the **condensation graph (DAG)** and perform **Topological Sorting**.  
3. Compute **Shortest and Longest Paths in a DAG** for task scheduling.

The resulting system models city-service tasks such as:
- street cleaning,  
- camera maintenance,  
- repair routes,  
where each dependency is represented as a directed weighted edge.

---

## 🧩 Project Structure
🧠 Algorithmic Pipeline
1. SCC Detection (Tarjan)

Time Complexity: O(V + E)

Counts DFS visits and low-links.

Outputs each SCC as a list of vertices.

2. Condensation Graph

Each SCC becomes one node.

Edges between components → DAG.

Parallel edges filtered via Set<Long>.

3. Topological Sorting (Kahn)

Computes indegrees and produces a valid order of components.

Counts edgesScanned.

4. Shortest Path in DAG

Dynamic-Programming DP over topological order.

Weight model: edge-weighted (transition costs).

5. Longest (Critical) Path in DAG

DP with max update instead of min.

Reconstructs critical chain of components.
