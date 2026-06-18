package com.traffic.graph;

import java.util.*;

/**
 * Dijkstra's Algorithm implementation using a Min-Heap (PriorityQueue).
 *
 * Time Complexity : O((V + E) log V)
 * Space Complexity: O(V)
 *
 * Weights are stored as int ×100 internally; results are converted back to double.
 */
public class Dijkstra {

    private final Graph graph;

    public Dijkstra(Graph graph) {
        this.graph = graph;
    }

    /**
     * Find the shortest path from source to destination.
     * @return ShortestPathResult with distance and node path, or null if unreachable.
     */
    public ShortestPathResult findShortestPath(int source, int destination) {

        // dist[nodeId] = shortest distance found so far (×100)
        Map<Integer, Integer> dist    = new HashMap<>();
        // prev[nodeId] = predecessor on shortest path
        Map<Integer, Integer> prev    = new HashMap<>();
        // visited set
        Set<Integer>          visited = new HashSet<>();

        // Min-heap: int[]{ distanceX100, nodeId }
        PriorityQueue<int[]> minHeap = new PriorityQueue<>(Comparator.comparingInt(a -> a[0]));

        // Initialise all distances to infinity
        for (int node : graph.getAllNodes()) {
            dist.put(node, Integer.MAX_VALUE);
            prev.put(node, -1);
        }

        dist.put(source, 0);
        minHeap.offer(new int[]{ 0, source });

        while (!minHeap.isEmpty()) {
            int[] curr     = minHeap.poll();
            int currDist   = curr[0];
            int currNode   = curr[1];

            if (visited.contains(currNode)) continue;
            visited.add(currNode);

            if (currNode == destination) break;   // early exit

            // Relax edges
            for (int[] neighbor : graph.getNeighbors(currNode)) {
                int nextNode   = neighbor[0];
                int edgeWeight = neighbor[1];

                if (visited.contains(nextNode)) continue;

                int newDist = currDist + edgeWeight;
                if (newDist < dist.getOrDefault(nextNode, Integer.MAX_VALUE)) {
                    dist.put(nextNode, newDist);
                    prev.put(nextNode, currNode);
                    minHeap.offer(new int[]{ newDist, nextNode });
                }
            }
        }

        // Destination unreachable
        if (dist.getOrDefault(destination, Integer.MAX_VALUE) == Integer.MAX_VALUE) {
            return null;
        }

        // Reconstruct path
        List<Integer> path = new ArrayList<>();
        for (int at = destination; at != -1; at = prev.getOrDefault(at, -1)) {
            path.add(0, at);
        }

        double totalDistance = dist.get(destination) / 100.0;
        return new ShortestPathResult(source, destination, path, totalDistance);
    }

    /**
     * Find shortest distances from source to ALL nodes (useful for congestion maps).
     * @return map of nodeId → shortest distance (minutes)
     */
    public Map<Integer, Double> dijkstraAllNodes(int source) {
        Map<Integer, Integer> dist    = new HashMap<>();
        Set<Integer>          visited = new HashSet<>();
        PriorityQueue<int[]>  minHeap = new PriorityQueue<>(Comparator.comparingInt(a -> a[0]));

        for (int node : graph.getAllNodes()) dist.put(node, Integer.MAX_VALUE);
        dist.put(source, 0);
        minHeap.offer(new int[]{ 0, source });

        while (!minHeap.isEmpty()) {
            int[] curr   = minHeap.poll();
            int currNode = curr[1];
            if (visited.contains(currNode)) continue;
            visited.add(currNode);

            for (int[] neighbor : graph.getNeighbors(currNode)) {
                int nextNode = neighbor[0];
                int newDist  = curr[0] + neighbor[1];
                if (!visited.contains(nextNode) && newDist < dist.getOrDefault(nextNode, Integer.MAX_VALUE)) {
                    dist.put(nextNode, newDist);
                    minHeap.offer(new int[]{ newDist, nextNode });
                }
            }
        }

        Map<Integer, Double> result = new HashMap<>();
        for (Map.Entry<Integer, Integer> e : dist.entrySet()) {
            result.put(e.getKey(), e.getValue() == Integer.MAX_VALUE ? -1.0 : e.getValue() / 100.0);
        }
        return result;
    }

    // -------------------------------------------------------
    //  Inner result class
    // -------------------------------------------------------
    public static class ShortestPathResult {
        public final int          source;
        public final int          destination;
        public final List<Integer> path;
        public final double        totalMinutes;

        public ShortestPathResult(int source, int destination,
                                  List<Integer> path, double totalMinutes) {
            this.source       = source;
            this.destination  = destination;
            this.path         = path;
            this.totalMinutes = totalMinutes;
        }
    }
}
