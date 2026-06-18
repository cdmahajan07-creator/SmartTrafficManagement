package com.traffic.db;

import com.traffic.graph.Graph;
import com.traffic.model.CongestionReport;
import com.traffic.model.Intersection;
import com.traffic.model.Road;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DBManager — all MySQL interactions via JDBC.
 * Update DB_URL / USER / PASSWORD before running.
 */
public class DBManager {

    private static final String DB_URL  = "jdbc:mysql://localhost:3306/smart_traffic?useSSL=false&serverTimezone=UTC";
    private static final String USER     = "root";
    private static final String PASSWORD = "your_password";   // ← change this

    private Connection conn;

    public DBManager() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("MySQL JDBC Driver not found. Add mysql-connector-java to classpath.", e);
        }
        conn = DriverManager.getConnection(DB_URL, USER, PASSWORD);
        System.out.println("[DB] Connected to smart_traffic database.");
    }

    // -------------------------------------------------------
    //  GRAPH LOADING
    // -------------------------------------------------------

    /** Load all nodes and edges from DB into a Graph object */
    public Graph loadGraph() throws SQLException {
        Graph graph = new Graph();

        // Load nodes
        String nodeSQL = "SELECT node_id, node_name FROM traffic_nodes";
        try (PreparedStatement ps = conn.prepareStatement(nodeSQL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                graph.addNode(rs.getInt("node_id"), rs.getString("node_name"));
            }
        }

        // Load edges with dynamic weights adjusted for current congestion
        String edgeSQL = """
            SELECT te.from_node, te.to_node, te.base_weight,
                   COALESCE(vl.vehicle_count, 0) AS vehicle_count
            FROM traffic_edges te
            LEFT JOIN (
                SELECT node_id, vehicle_count
                FROM vehicle_logs
                WHERE logged_at = (SELECT MAX(logged_at) FROM vehicle_logs v2 WHERE v2.node_id = vehicle_logs.node_id)
            ) vl ON vl.node_id = te.to_node
            """;
        try (PreparedStatement ps = conn.prepareStatement(edgeSQL);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                int    from         = rs.getInt("from_node");
                int    to           = rs.getInt("to_node");
                double baseWeight   = rs.getDouble("base_weight");
                int    vehicleCount = rs.getInt("vehicle_count");
                // Dynamic weight = base + congestion penalty
                double dynWeight    = computeDynamicWeight(baseWeight, vehicleCount);
                graph.addEdge(from, to, dynWeight);
            }
        }

        System.out.printf("[DB] Graph loaded: %d nodes.%n", graph.getNodeCount());
        return graph;
    }

    /** Congestion penalty: adds up to 2× base weight at critical density */
    private double computeDynamicWeight(double baseWeight, int vehicleCount) {
        double penalty;
        if      (vehicleCount >= 350) penalty = 2.0;
        else if (vehicleCount >= 250) penalty = 1.5;
        else if (vehicleCount >= 150) penalty = 1.2;
        else                          penalty = 1.0;
        return baseWeight * penalty;
    }

    // -------------------------------------------------------
    //  VEHICLE LOG CRUD
    // -------------------------------------------------------

    /** Fetch all intersections */
    public List<Intersection> getAllIntersections() throws SQLException {
        List<Intersection> list = new ArrayList<>();
        String sql = "SELECT node_id, node_name, location, latitude, longitude FROM traffic_nodes ORDER BY node_id";
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Intersection(
                    rs.getInt("node_id"),
                    rs.getString("node_name"),
                    rs.getString("location"),
                    rs.getDouble("latitude"),
                    rs.getDouble("longitude")
                ));
            }
        }
        return list;
    }

    /** Insert a new vehicle log entry */
    public void insertVehicleLog(int nodeId, int vehicleCount) throws SQLException {
        String level = vehicleCount >= 350 ? "CRITICAL"
                     : vehicleCount >= 250 ? "HIGH"
                     : vehicleCount >= 150 ? "MEDIUM" : "LOW";
        String sql = "INSERT INTO vehicle_logs (node_id, vehicle_count, density_level) VALUES (?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, nodeId);
            ps.setInt(2, vehicleCount);
            ps.setString(3, level);
            ps.executeUpdate();
        }
    }

    /** Fetch latest vehicle density for each node */
    public List<int[]> getLatestDensity() throws SQLException {
        // Returns list of int[]{ nodeId, vehicleCount }
        List<int[]> list = new ArrayList<>();
        String sql = """
            SELECT node_id, vehicle_count FROM vehicle_logs
            WHERE logged_at = (
                SELECT MAX(logged_at) FROM vehicle_logs v2 WHERE v2.node_id = vehicle_logs.node_id
            )
            ORDER BY vehicle_count DESC
            """;
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new int[]{ rs.getInt("node_id"), rs.getInt("vehicle_count") });
            }
        }
        return list;
    }

    // -------------------------------------------------------
    //  SIGNAL TIMING
    // -------------------------------------------------------

    public void insertSignalTiming(int nodeId, int green, int red, String reason) throws SQLException {
        String sql = "INSERT INTO signal_timings (node_id, green_duration, red_duration, reason) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, nodeId);
            ps.setInt(2, green);
            ps.setInt(3, red);
            ps.setString(4, reason);
            ps.executeUpdate();
        }
    }

    // -------------------------------------------------------
    //  CONGESTION REPORT
    // -------------------------------------------------------

    /** Generate and store a congestion report using SQL aggregates */
    public CongestionReport generateCongestionReport(int routeFrom, int routeTo,
                                                      List<String> routeDetails) throws SQLException {
        String sql = """
            SELECT
                COUNT(DISTINCT n.node_id)                         AS total_nodes,
                SUM(CASE WHEN vl.density_level IN ('HIGH','CRITICAL') THEN 1 ELSE 0 END) AS congested,
                AVG(vl.vehicle_count)                             AS avg_density,
                (SELECT node_id FROM vehicle_logs
                 WHERE logged_at = (SELECT MAX(logged_at) FROM vehicle_logs v3 WHERE v3.node_id = vehicle_logs.node_id)
                 ORDER BY vehicle_count DESC LIMIT 1)             AS worst_node_id
            FROM traffic_nodes n
            JOIN vehicle_logs vl ON vl.node_id = n.node_id
            WHERE vl.logged_at = (
                SELECT MAX(logged_at) FROM vehicle_logs v2 WHERE v2.node_id = vl.node_id
            )
            """;

        CongestionReport report;
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            int    totalNodes     = rs.getInt("total_nodes");
            int    congestedNodes = rs.getInt("congested");
            double avgDensity     = rs.getDouble("avg_density");
            int    worstNodeId    = rs.getInt("worst_node_id");

            // Fetch worst node name
            String worstName = getNodeName(worstNodeId);
            report = new CongestionReport(totalNodes, congestedNodes, avgDensity, worstNodeId, worstName);
            report.setRouteDetails(routeDetails, routeFrom, routeTo);
        }

        // Persist report
        String routeStr = routeDetails == null ? "N/A" : String.join(" → ", routeDetails);
        String insertSQL = """
            INSERT INTO congestion_reports
            (report_name, total_nodes, congested_nodes, avg_density,
             worst_node_id, best_route_from, best_route_to, route_details)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?)
            """;
        try (PreparedStatement ps = conn.prepareStatement(insertSQL)) {
            ps.setString(1, "Report-" + System.currentTimeMillis());
            ps.setInt(2, report.getTotalNodes());
            ps.setInt(3, report.getCongestedNodes());
            ps.setDouble(4, report.getAvgDensity());
            ps.setInt(5, report.getWorstNodeId());
            ps.setInt(6, routeFrom);
            ps.setInt(7, routeTo);
            ps.setString(8, routeStr);
            ps.executeUpdate();
        }

        return report;
    }

    /** Fetch node name by ID */
    public String getNodeName(int nodeId) throws SQLException {
        String sql = "SELECT node_name FROM traffic_nodes WHERE node_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, nodeId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString("node_name") : "Unknown";
            }
        }
    }

    public void close() {
        try { if (conn != null && !conn.isClosed()) conn.close(); }
        catch (SQLException ignored) {}
    }
}
