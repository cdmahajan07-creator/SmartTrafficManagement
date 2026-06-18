package com.traffic.model;

import java.util.List;

public class CongestionReport {
    private int          totalNodes;
    private int          congestedNodes;
    private double       avgDensity;
    private int          worstNodeId;
    private String       worstNodeName;
    private List<String> routeDetails;
    private int          routeFrom;
    private int          routeTo;

    public CongestionReport(int totalNodes, int congestedNodes, double avgDensity,
                            int worstNodeId, String worstNodeName) {
        this.totalNodes     = totalNodes;
        this.congestedNodes = congestedNodes;
        this.avgDensity     = avgDensity;
        this.worstNodeId    = worstNodeId;
        this.worstNodeName  = worstNodeName;
    }

    public int    getTotalNodes()      { return totalNodes; }
    public int    getCongestedNodes()  { return congestedNodes; }
    public double getAvgDensity()      { return avgDensity; }
    public int    getWorstNodeId()     { return worstNodeId; }
    public String getWorstNodeName()   { return worstNodeName; }
    public List<String> getRouteDetails() { return routeDetails; }
    public void setRouteDetails(List<String> rd, int from, int to) {
        this.routeDetails = rd;
        this.routeFrom    = from;
        this.routeTo      = to;
    }
    public int getRouteFrom() { return routeFrom; }
    public int getRouteTo()   { return routeTo; }
}
