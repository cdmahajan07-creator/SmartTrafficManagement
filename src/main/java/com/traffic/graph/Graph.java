package com.traffic.graph;

import java.util.*;

/**
 * Directed weighted graph using an adjacency list (HashMap → LinkedList of int[]{toNode, weight*100}).
 * Weights are stored as integers (×100) to avoid floating-point issues in comparisons.
 */
public class Graph {

    // nodeId → list of int[]{ toNode, weightX100 }
    private final Map<Integer, List<int[]>> adjList;
    // nodeId → node name (for display)
    private final Map<Integer, String> nodeNames;
    private int nodeCount;

    public Graph() {
        adjList   = new HashMap<>();
        nodeNames = new HashMap<>();
    }

    /** Add a node (intersection) */
    public void addNode(int nodeId, String name) {
        adjList.putIfAbsent(nodeId, new LinkedList<>());
        nodeNames.put(nodeId, name);
        nodeCount = nodeNames.size();
    }

    /** Add a directed edge (road) with a floating-point weight */
    public void addEdge(int fromNode, int toNode, double weight) {
        adjList.computeIfAbsent(fromNode, k -> new LinkedList<>())
               .add(new int[]{ toNode, (int)(weight * 100) });
    }

    /** Update edge weight (used when congestion data changes dynamic weights) */
    public void updateEdgeWeight(int fromNode, int toNode, double newWeight) {
        List<int[]> edges = adjList.get(fromNode);
        if (edges == null) return;
        for (int[] edge : edges) {
            if (edge[0] == toNode) {
                edge[1] = (int)(newWeight * 100);
                return;
            }
        }
    }

    public List<int[]> getNeighbors(int nodeId) {
        return adjList.getOrDefault(nodeId, Collections.emptyList());
    }

    public Set<Integer> getAllNodes() {
        return adjList.keySet();
    }

    public String getNodeName(int nodeId) {
        return nodeNames.getOrDefault(nodeId, "Node-" + nodeId);
    }

    public int getNodeCount() { return nodeCount; }

    /** Print adjacency list for debugging */
    public void printGraph() {
        System.out.println("\n--- Adjacency List ---");
        for (Map.Entry<Integer, List<int[]>> entry : adjList.entrySet()) {
            int src = entry.getKey();
            System.out.printf("  %-20s → ", nodeNames.get(src));
            for (int[] e : entry.getValue()) {
                System.out.printf("%s(%.1f min)  ", nodeNames.get(e[0]), e[1] / 100.0);
            }
            System.out.println();
        }
        System.out.println("----------------------");
    }
}
