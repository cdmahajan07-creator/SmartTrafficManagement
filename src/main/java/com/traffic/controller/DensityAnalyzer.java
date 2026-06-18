package com.traffic.controller;

import com.traffic.db.DBManager;

import java.sql.SQLException;
import java.util.*;

/**
 * DensityAnalyzer — reads vehicle_logs from DB and computes
 * per-intersection congestion scores and density levels.
 */
public class DensityAnalyzer {

    private final DBManager db;

    // nodeId → current vehicle count (latest snapshot)
    private final Map<Integer, Integer> densityMap = new HashMap<>();

    public DensityAnalyzer(DBManager db) {
        this.db = db;
    }

    /** Load latest vehicle counts from DB into densityMap */
    public void refresh() throws SQLException {
        densityMap.clear();
        List<int[]> data = db.getLatestDensity();
        for (int[] row : data) {
            densityMap.put(row[0], row[1]);
        }
    }

    /** Simulate a new traffic snapshot: random vehicle counts ±20% of current */
    public void simulateNewCycle() throws SQLException {
        Random rng = new Random();
        for (Map.Entry<Integer, Integer> entry : densityMap.entrySet()) {
            int nodeId   = entry.getKey();
            int current  = entry.getValue();
            int delta    = (int)(current * 0.2);
            int newCount = Math.max(0, current + rng.nextInt(2 * delta + 1) - delta);
            db.insertVehicleLog(nodeId, newCount);
        }
        refresh();   // reload updated values
        System.out.println("[DensityAnalyzer] New cycle simulated and logged.");
    }

    /** Get vehicle count for a node */
    public int getVehicleCount(int nodeId) {
        return densityMap.getOrDefault(nodeId, 0);
    }

    /** Classify density level */
    public String getDensityLevel(int nodeId) {
        int count = getVehicleCount(nodeId);
        if (count >= 350) return "CRITICAL";
        if (count >= 250) return "HIGH";
        if (count >= 150) return "MEDIUM";
        return "LOW";
    }

    /**
     * Congestion score: 0.0 (free) – 1.0 (gridlock).
     * Used by TrafficController to compute signal timing.
     */
    public double getCongestionScore(int nodeId) {
        int count = getVehicleCount(nodeId);
        return Math.min(1.0, count / 400.0);
    }

    /** Return node IDs sorted by vehicle count descending */
    public List<Integer> getRankedNodes() {
        List<Integer> nodes = new ArrayList<>(densityMap.keySet());
        nodes.sort((a, b) -> densityMap.get(b) - densityMap.get(a));
        return nodes;
    }

    /** Print a formatted density table */
    public void printDensityTable(Map<Integer, String> nodeNames) {
        System.out.println("\n┌─────────────────────────────────────────────────────┐");
        System.out.println("│           VEHICLE DENSITY — CURRENT SNAPSHOT         │");
        System.out.println("├──────┬──────────────────────┬──────────┬─────────────┤");
        System.out.println("│  ID  │ Intersection          │ Vehicles │ Level       │");
        System.out.println("├──────┼──────────────────────┼──────────┼─────────────┤");

        for (int nodeId : getRankedNodes()) {
            int    count = getVehicleCount(nodeId);
            String level = getDensityLevel(nodeId);
            String name  = nodeNames.getOrDefault(nodeId, "Node-" + nodeId);
            String bar   = buildBar(count);
            System.out.printf("│  %-3d │ %-20s │  %-7d │ %-11s │%n",
                              nodeId, name, count, level);
        }
        System.out.println("└──────┴──────────────────────┴──────────┴─────────────┘");
    }

    private String buildBar(int count) {
        int filled = Math.min(20, count / 20);
        return "█".repeat(filled) + "░".repeat(20 - filled);
    }

    public Map<Integer, Integer> getDensityMap() { return Collections.unmodifiableMap(densityMap); }
}
