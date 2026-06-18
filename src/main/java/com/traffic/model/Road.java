package com.traffic.model;

public class Road {
    private int    edgeId;
    private int    fromNode;
    private int    toNode;
    private String roadName;
    private double distanceKm;
    private int    speedLimitKph;
    private double baseWeight;      // free-flow travel time (minutes)
    private double dynamicWeight;   // adjusted for current congestion

    public Road(int edgeId, int fromNode, int toNode, String roadName,
                double distanceKm, int speedLimitKph, double baseWeight) {
        this.edgeId       = edgeId;
        this.fromNode     = fromNode;
        this.toNode       = toNode;
        this.roadName     = roadName;
        this.distanceKm   = distanceKm;
        this.speedLimitKph = speedLimitKph;
        this.baseWeight   = baseWeight;
        this.dynamicWeight = baseWeight;
    }

    public int    getEdgeId()        { return edgeId; }
    public int    getFromNode()      { return fromNode; }
    public int    getToNode()        { return toNode; }
    public String getRoadName()      { return roadName; }
    public double getDistanceKm()    { return distanceKm; }
    public int    getSpeedLimitKph() { return speedLimitKph; }
    public double getBaseWeight()    { return baseWeight; }
    public double getDynamicWeight() { return dynamicWeight; }
    public void   setDynamicWeight(double w) { this.dynamicWeight = w; }

    @Override
    public String toString() {
        return String.format("%s (%.1f km, %.1f min)", roadName, distanceKm, dynamicWeight);
    }
}
