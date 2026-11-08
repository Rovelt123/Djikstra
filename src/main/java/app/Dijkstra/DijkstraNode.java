package app.Dijkstra;

import java.util.HashMap;
import java.util.Map;

public class DijkstraNode {
    private String name;
    private Map<DijkstraNode, Double> neighbors;

    public DijkstraNode(String name) {
        this.name = name;
        this.neighbors = new HashMap<>();
    }

    public String getName() {
        return name;
    }

    public Map<DijkstraNode, Double> getNeighbors() {
        return neighbors;
    }

    public void addNeighbor(DijkstraNode neighbor, double weight) {
        neighbors.put(neighbor, weight);
    }
}