package com.traffic.model;

public class Intersection {
    private int nodeId;
    private String nodeName;
    private String location;
    private double latitude;
    private double longitude;

    public Intersection(int nodeId, String nodeName, String location,
                        double latitude, double longitude) {
        this.nodeId    = nodeId;
        this.nodeName  = nodeName;
        this.location  = location;
        this.latitude  = latitude;
        this.longitude = longitude;
    }

    public int    getNodeId()    { return nodeId; }
    public String getNodeName()  { return nodeName; }
    public String getLocation()  { return location; }
    public double getLatitude()  { return latitude; }
    public double getLongitude() { return longitude; }

    @Override
    public String toString() {
        return String.format("[%d] %s (%s)", nodeId, nodeName, location);
    }
}
