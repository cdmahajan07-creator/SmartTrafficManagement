# Smart Traffic Management System
**Java | DSA | MySQL** — B.E. Electronics & Telecommunication, PICT Pune

---

## What This Project Does

- Analyses vehicle density at intersections and dynamically suggests signal timings
- Implements **Dijkstra's shortest path algorithm** (via adjacency list + min-heap) for optimal traffic routing
- Uses a **MySQL database** to store traffic data and generate congestion analysis reports
- Simulates live traffic cycles with randomised vehicle count updates

---

## Project Structure

```
SmartTrafficManagement/
├── src/main/java/com/traffic/
│   ├── Main.java                        # CLI entry point
│   ├── controller/
│   │   ├── TrafficController.java       # Signal timing + route orchestration
│   │   └── DensityAnalyzer.java         # Vehicle density scoring
│   ├── graph/
│   │   ├── Graph.java                   # Adjacency list (HashMap + LinkedList)
│   │   └── Dijkstra.java                # Shortest path (PriorityQueue min-heap)
│   ├── db/
│   │   └── DBManager.java               # All JDBC / MySQL operations
│   └── model/
│       ├── Intersection.java
│       ├── Road.java
│       └── CongestionReport.java
├── sql/
│   ├── schema.sql                       # Table definitions
│   └── sample_data.sql                  # 10 Pune intersections + roads
├── lib/
│   └── mysql-connector-java-8.0.33.jar  # ← download and place here
└── README.md
```

---

## Setup

### 1. MySQL Setup
```sql
-- In MySQL Workbench or CLI:
source sql/schema.sql;
source sql/sample_data.sql;
```

### 2. JDBC Driver
Download `mysql-connector-java-8.0.33.jar` from:
https://dev.mysql.com/downloads/connector/j/

Place it in the `lib/` folder.

### 3. Update Credentials
Open `src/main/java/com/traffic/db/DBManager.java` and update:
```java
private static final String USER     = "root";
private static final String PASSWORD = "your_password";
```

---

## Compile & Run

```bash
# From project root

# Compile
javac -cp lib/mysql-connector-java-8.0.33.jar \
      -d out \
      $(find src -name "*.java")

# Run
java -cp "out:lib/mysql-connector-java-8.0.33.jar" com.traffic.Main

# On Windows (use semicolon):
# java -cp "out;lib/mysql-connector-java-8.0.33.jar" com.traffic.Main
```

---

## DSA Concepts Used

| Concept | Class | Details |
|---|---|---|
| Graph (Adjacency List) | `Graph.java` | `HashMap<Integer, List<int[]>>` |
| Dijkstra's Algorithm | `Dijkstra.java` | Min-heap `PriorityQueue<int[]>` |
| Min-Heap | `Dijkstra.java` | `Comparator.comparingInt` |
| HashMap | `Graph.java`, `DensityAnalyzer.java` | O(1) node lookup |
| Dynamic Edge Weights | `DBManager.loadGraph()` | Congestion-adjusted travel time |

**Time Complexity:** O((V + E) log V) for Dijkstra
**Space Complexity:** O(V + E)

---

## CLI Menu Options

```
1. View all intersections
2. View current vehicle density
3. Compute & store signal timings
4. Find optimal route (shortest path)
5. Generate congestion analysis report
6. Simulate new traffic cycle
7. Print graph adjacency list
0. Exit
```

---

## CV Claims Coverage

| CV Statement | Implementation |
|---|---|
| Analyse vehicle density and dynamically suggest signal timings | `DensityAnalyzer` + `TrafficController.computeAndStoreSignalTimings()` |
| Graph algorithms and shortest-path techniques | `Graph.java` (adjacency list) + `Dijkstra.java` |
| MySQL database to store traffic data | `schema.sql` — 5 tables |
| Congestion analysis reports | `DBManager.generateCongestionReport()` with SQL aggregates |
