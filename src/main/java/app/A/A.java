
package app.A;

import java.util.*;

public class A {
    // 0 = Åben
    // 1 = Lukket
    final static int[][] grid = {
            {0,0,0,0,0,1,0,0},
            {0,1,0,0,0,0,0,0},
            {0,1,0,1,0,0,0,0},
            {0,1,0,0,0,1,0,0},
            {0,1,1,1,0,0,0,0},
            {0,0,0,0,0,0,0,0},
            {0,0,0,1,0,1,0,0},
            {0,0,0,1,0,1,0,0},
    };
    final static int rows = grid.length;
    final static int cols = grid[0].length;

    public static void main() {
        // Bygger alle noder
        ANode[][] nodes = new ANode[rows][cols];
        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                if (grid[row][col] == 0) {
                    nodes[row][col] = new ANode(row, col);
                }
            }
        }

        // Forbinder naboer i alle fire retninger og med urettede kanter
        int[][] directions = {{0,1}, {0,-1}, {1,0}, {-1,0}};
        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                if (nodes[row][col] == null) continue;
                for (int[] direction : directions) {
                    int x = row + direction[0], y = col + direction[1];
                    if (x >= 0 && x < rows && y >= 0 && y < cols) {
                        if (nodes[x][y] != null) {
                            nodes[row][col].addNeighbor(nodes[x][y]);
                        }
                    }
                }
            }
        }

        ANode startNode = nodes[0][0];
        ANode destination = nodes[7][7];

        if (destination == null) {
            System.out.println("Destinationen er blokeret!");
            return;
        }

        findShortestPath(startNode, destination);

    }

    // Manhatten afstand som heuristik
    static int heuristic(ANode node, ANode destination) {
        return Math.abs(destination.getRow() - node.getRow()) + Math.abs(destination.getCol() - node.getCol());
    }

    // Helper metode
    static class NodeWithDist implements Comparable<NodeWithDist> {
        ANode node;
        int gCost;
        int fCost;

        public NodeWithDist(ANode node, int gCost, int hCost) {
            this.node = node;
            this.gCost = gCost;
            this.fCost = gCost + hCost;
        }

        @Override
        public int compareTo(NodeWithDist other) {
            return Integer.compare(this.fCost, other.fCost);
        }
    }

    public static void findShortestPath(ANode startNode, ANode destination) {

        Map<ANode, Integer> dist = new HashMap<>();
        Map<ANode, ANode> prev = new HashMap<>();
        Set<ANode> visited = new HashSet<>();

        PriorityQueue<NodeWithDist> priorityQueue = new PriorityQueue<>();
        priorityQueue.add(new NodeWithDist(startNode, 0, heuristic(startNode, destination)));
        dist.put(startNode, 0);

        while (!priorityQueue.isEmpty()) {

            NodeWithDist currentNode = priorityQueue.poll();

            if (currentNode.node.equals(destination)) break;
            if (visited.contains(currentNode.node)) continue;
            visited.add(currentNode.node);

            for (ANode nextNode : currentNode.node.getNeighbors()) {
                if (visited.contains(nextNode)) continue;

                int newDist = currentNode.gCost + 1;

                if (newDist < dist.getOrDefault(nextNode, Integer.MAX_VALUE)) {
                    dist.put(nextNode, newDist);
                    prev.put(nextNode, currentNode.node);

                    int heuristicCost = heuristic(nextNode, destination);

                    priorityQueue.add(new NodeWithDist(nextNode, newDist, heuristicCost));
                }
            }

        }

        findPath(destination, prev);

    }

    public static void findPath(ANode destination, Map<ANode, ANode> prev) {
        // Rekonstruer stien via prev
        List<String> path = new ArrayList<>();
        ANode step = destination;
        while (step != null) {
            path.add(0, "(" + step.getRow() + "," + step.getCol() + ")");
            step = prev.get(step);
        }

        System.out.println("Korteste vej: " + path);
        System.out.println("Antal skridt: " + (path.size() - 1));
    }


}
