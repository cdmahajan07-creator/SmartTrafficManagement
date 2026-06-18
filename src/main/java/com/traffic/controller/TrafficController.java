package com.traffic.controller;

import com.traffic.db.DBManager;
import com.traffic.graph.Dijkstra;
import com.traffic.graph.Graph;
import com.traffic.model.CongestionReport;

import java.sql.SQLException;
import java.util.*;

/**
 * TrafficController — core orchestrator.
 *
 * Responsibilities:
 *  1. Compute dynamic signal timings based on congestion score.
 *  2. Trigger Dijkstra for optimal routing queries.
 *  3. Produce and persist congestion reports.
 */
public class TrafficController {

    // Signal bounds (seconds)
    private static final int MIN_GREEN  = 15;
    private static final int MAX_GREEN  = 90;
    private static final int MIN_RED    = 20;
    private static final int MAX_RED    = 120;
    private static final int YELLOW     = 3;

    private final DBManager      db;
    private final DensityAnalyzer analyzer;
    private final Graph           graph;
    private final Dijkstra        dijkstra;

    public TrafficController(DBManager db, DensityAnalyzer analyzer, Graph graph) {
        this.db       = db;
        this.analyzer = analyzer;
        this.graph    = graph;
        this.dijkstra = new Dijkstra(graph);
    }

    // -------------------------------------------------------
    //  SIGNAL TIMING
    // -------------------------------------------------------

    /**
     * Compute and persist signal timings for every intersection.
     * Higher congestion → longer green phase.
     */
    public void computeAndStoreSignalTimings() throws SQLException {
        System.out.println("\n[TrafficController] Computing dynamic signal timings...");
        System.out.println("┌──────┬──────────────────────┬────────┬────────┬───────────────────────────────┐");
        System.out.println("│  ID  │ Intersection          │ Green  │  Red   │ Reason                        │");
        System.out.println("├──────┼──────────────────────┼────────┼────────┼───────────────────────────────┤");

        for (int nodeId : graph.getAllNodes()) {
            double score  = analyzer.getCongestionScore(nodeId);
            int    green  = (int)(MIN_GREEN + score * (MAX_GREEN - MIN_GREEN));
            int    red    = (int)(MAX_RED   - score * (MAX_RED   - MIN_RED));
            String reason = buildReason(score, analyzer.getVehicleCount(nodeId));

            db.insertSignalTiming(nodeId, green, red, reason);

            System.out.printf("│  %-3d │ %-20s │  %3ds  │  %3ds  │ %-29s │%n",
                nodeId,
                graph.getNodeName(nodeId),
                green, red, reason);
        }
        System.out.println("└──────┴──────────────────────┴────────┴────────┴───────────────────────────────┘");
    }

    private String buildReason(double score, int count) {
        if (score >= 0.875) return "CRITICAL — max green assigned";
        if (score >= 0.625) return "High density (" + count + " vehicles)";
        if (score >= 0.375) return "Moderate flow (" + count + " vehicles)";
        return "Free flow (" + count + " vehicles)";
    }

    // -------------------------------------------------------
    //  SHORTEST PATH / ROUTING
    // -------------------------------------------------------

    /**
     * Find and print the optimal route between two intersections.
     * Uses dynamic weights (congestion-adjusted) already loaded in Graph.
     */
    public Dijkstra.ShortestPathResult findOptimalRoute(int fromNode, int toNode) {
        System.out.printf("%n[TrafficController] Finding optimal route: %s → %s%n",
            graph.getNodeName(fromNode), graph.getNodeName(toNode));

        Dijkstra.ShortestPathResult result = dijkstra.findShortestPath(fromNode, toNode);

        if (result == null) {
            System.out.println("  ✗ No route found between these intersections.");
            return null;
        }

        System.out.println("\n  ✓ Optimal Route Found:");
        System.out.println("  ┌─────────────────────────────────────────────────┐");
        System.out.print("  │  Path: ");
        StringJoiner sj = new StringJoiner(" → ");
        for (int node : result.path) sj.add(graph.getNodeName(node));
        System.out.println(sj);
        System.out.printf("  │  Estimated travel time: %.1f minutes%n", result.totalMinutes);
        System.out.println("  │  (Congestion-adjusted weights applied)");
        System.out.println("  └─────────────────────────────────────────────────┘");

        return result;
    }

    // -------------------------------------------------------
    //  CONGESTION REPORT
    // -------------------------------------------------------

    public CongestionReport generateReport(int routeFrom, int routeTo) throws SQLException {
        Dijkstra.ShortestPathResult route = findOptimalRoute(routeFrom, routeTo);

        List<String> routeNames = new ArrayList<>();
        if (route != null) {
            for (int node : route.path) routeNames.add(graph.getNodeName(node));
        }

        CongestionReport report = db.generateCongestionReport(routeFrom, routeTo, routeNames);
        printReport(report, route);
        return report;
    }

    private void printReport(CongestionReport r, Dijkstra.ShortestPathResult route) {
        System.out.println("\n╔══════════════════════════════════════════════════════╗");
        System.out.println("║          CONGESTION ANALYSIS REPORT                  ║");
        System.out.println("╠══════════════════════════════════════════════════════╣");
        System.out.printf("║  Total intersections monitored : %-5d               ║%n", r.getTotalNodes());
        System.out.printf("║  Congested (HIGH + CRITICAL)   : %-5d               ║%n", r.getCongestedNodes());
        System.out.printf("║  Average vehicle density       : %-6.1f              ║%n", r.getAvgDensity());
        System.out.printf("║  Most congested intersection   : %-20s  ║%n", r.getWorstNodeName());
        if (route != null) {
            System.out.printf("║  Optimal route time            : %.1f min             ║%n", route.totalMinutes);
        }
        System.out.println("╚══════════════════════════════════════════════════════╝");
        System.out.println("  [DB] Report saved to congestion_reports table.");
    }
}
