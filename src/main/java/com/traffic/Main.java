package com.traffic;

import com.traffic.controller.DensityAnalyzer;
import com.traffic.controller.TrafficController;
import com.traffic.db.DBManager;
import com.traffic.graph.Graph;
import com.traffic.model.Intersection;

import java.sql.SQLException;
import java.util.*;

/**
 * Smart Traffic Management System — Entry Point
 * ---------------------------------------------
 * Prerequisites:
 *   1. MySQL running with smart_traffic DB (run sql/schema.sql + sql/sample_data.sql)
 *   2. Update DBManager.java: USER, PASSWORD
 *   3. Add mysql-connector-java-8.x.x.jar to classpath
 *
 * Compile:
 *   javac -cp lib/mysql-connector-java-8.0.33.jar \
 *         -d out \
 *         $(find src -name "*.java")
 *
 * Run:
 *   java -cp out:lib/mysql-connector-java-8.0.33.jar com.traffic.Main
 */
public class Main {

    private static DBManager        db;
    private static Graph            graph;
    private static DensityAnalyzer  analyzer;
    private static TrafficController controller;
    private static Scanner          scanner = new Scanner(System.in);

    public static void main(String[] args) {
        printBanner();

        try {
            db       = new DBManager();
            graph    = db.loadGraph();
            analyzer = new DensityAnalyzer(db);
            analyzer.refresh();
            controller = new TrafficController(db, analyzer, graph);

            runMenu();

        } catch (SQLException e) {
            System.err.println("[ERROR] Database connection failed: " + e.getMessage());
            System.err.println("  → Make sure MySQL is running and credentials in DBManager.java are correct.");
        } finally {
            if (db != null) db.close();
            scanner.close();
        }
    }

    // -------------------------------------------------------
    //  MENU
    // -------------------------------------------------------

    private static void runMenu() throws SQLException {
        boolean running = true;
        while (running) {
            printMenu();
            int choice = readInt("Enter choice: ");
            System.out.println();
            switch (choice) {
                case 1 -> showAllIntersections();
                case 2 -> showDensitySnapshot();
                case 3 -> computeSignalTimings();
                case 4 -> findRoute();
                case 5 -> generateReport();
                case 6 -> simulateNewCycle();
                case 7 -> graph.printGraph();
                case 0 -> { System.out.println("Exiting... Goodbye!"); running = false; }
                default -> System.out.println("  Invalid option. Please try again.");
            }
        }
    }

    private static void printMenu() {
        System.out.println("\n━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
        System.out.println("  SMART TRAFFIC MANAGEMENT SYSTEM — MENU");
        System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
        System.out.println("  1. View all intersections");
        System.out.println("  2. View current vehicle density");
        System.out.println("  3. Compute & store signal timings");
        System.out.println("  4. Find optimal route (shortest path)");
        System.out.println("  5. Generate congestion analysis report");
        System.out.println("  6. Simulate new traffic cycle");
        System.out.println("  7. Print graph adjacency list");
        System.out.println("  0. Exit");
        System.out.println("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
    }

    // -------------------------------------------------------
    //  MENU ACTIONS
    // -------------------------------------------------------

    private static void showAllIntersections() throws SQLException {
        List<Intersection> list = db.getAllIntersections();
        System.out.println("\n  Intersections in the network:");
        System.out.println("  ┌──────┬──────────────────────┬───────────────────────────────────┐");
        System.out.println("  │  ID  │ Name                 │ Location                          │");
        System.out.println("  ├──────┼──────────────────────┼───────────────────────────────────┤");
        for (Intersection i : list) {
            System.out.printf("  │  %-3d │ %-20s │ %-33s │%n",
                i.getNodeId(), i.getNodeName(), i.getLocation());
        }
        System.out.println("  └──────┴──────────────────────┴───────────────────────────────────┘");
    }

    private static void showDensitySnapshot() {
        Map<Integer, String> names = new HashMap<>();
        for (int id : graph.getAllNodes()) names.put(id, graph.getNodeName(id));
        analyzer.printDensityTable(names);
    }

    private static void computeSignalTimings() throws SQLException {
        controller.computeAndStoreSignalTimings();
        System.out.println("  [DB] Timings saved to signal_timings table.");
    }

    private static void findRoute() throws SQLException {
        showAllIntersections();
        int from = readInt("\n  Enter FROM node ID: ");
        int to   = readInt("  Enter TO   node ID: ");
        controller.findOptimalRoute(from, to);
    }

    private static void generateReport() throws SQLException {
        showAllIntersections();
        int from = readInt("\n  Enter FROM node ID for best-route analysis: ");
        int to   = readInt("  Enter TO   node ID for best-route analysis: ");
        controller.generateReport(from, to);
    }

    private static void simulateNewCycle() throws SQLException {
        System.out.println("  Simulating new traffic cycle...");
        analyzer.simulateNewCycle();
        // Reload graph with updated weights
        graph = db.loadGraph();
        controller = new TrafficController(db, analyzer, graph);
        System.out.println("  Graph weights updated with new congestion data.");
        showDensitySnapshot();
    }

    // -------------------------------------------------------
    //  HELPERS
    // -------------------------------------------------------

    private static int readInt(String prompt) {
        System.out.print(prompt);
        while (!scanner.hasNextInt()) {
            System.out.print("  Please enter a number: ");
            scanner.next();
        }
        int val = scanner.nextInt();
        scanner.nextLine();
        return val;
    }

    private static void printBanner() {
        System.out.println("""
            ╔══════════════════════════════════════════════════════════╗
            ║      SMART TRAFFIC MANAGEMENT SYSTEM                     ║
            ║      Java + DSA + MySQL                                  ║
            ║      B.E. Electronics & Telecom — PICT, Pune             ║
            ╚══════════════════════════════════════════════════════════╝
            """);
    }
}
