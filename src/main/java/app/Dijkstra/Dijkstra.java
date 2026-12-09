
package app.Dijkstra;

import java.util.*;

public class Dijkstra {

    public static void main(String[] args) {

        DijkstraNode Albertslund = DijkstraNode.builder().name("Albertslund").build();
        DijkstraNode Taastrup = DijkstraNode.builder().name("Taastrup").build();
        DijkstraNode Vanløse = DijkstraNode.builder().name("Vanløse").build();

        DijkstraNode Glostrup = DijkstraNode.builder().name("Glostrup")
            .neighbor(Albertslund, 4.6)
            .build();

        DijkstraNode Valby = DijkstraNode.builder().name("Valby")
            .neighbor(Vanløse, 4.4)
            .build();

        DijkstraNode Brøndby = DijkstraNode.builder().name("Brøndby")
            .neighbor(Glostrup, 3.2)
            .neighbor(Albertslund, 3.2)
            .neighbor(Taastrup, 10.4)
            .build();

        DijkstraNode Rødovre = DijkstraNode.builder().name("Rødovre")
            .neighbor(Valby, 3.8)
            .neighbor(Glostrup, 4.8)
            .neighbor(Vanløse, 4.3)
            .build();

        DijkstraNode Hvidovre = DijkstraNode.builder().name("Hvidovre")
            .neighbor(Brøndby, 8.2)
            .neighbor(Glostrup, 10.3)
            .neighbor(Rødovre, 4.0)
            .neighbor(Valby, 5.3)
            .build();

        Map<String, Object> result = navigateShortestPath(Hvidovre, Albertslund);
        assert result != null;
        if (result.isEmpty()) {
            System.out.println("No shortest path found");
        }

        System.out.println("The shortest path is:");
        System.out.println(result.get("path"));

        System.out.println("Total distance: " + result.get("distance"));
    }


    private static Map<String, Object> navigateShortestPath(DijkstraNode startPoint, DijkstraNode endPoint) {

        Map<DijkstraNode, Double> destination = new HashMap<>();
        Map<DijkstraNode, DijkstraNode> previous = new HashMap<>();
        Set<DijkstraNode> visited = new HashSet<>();

        PriorityQueue<NodeWithDist> queue = new PriorityQueue<>();

        destination.put(startPoint, 0.0);
        queue.add(new NodeWithDist(startPoint, 0.0));

        int step = 1;

        System.out.println("------------------------------------");
        System.out.println("Start: " + startPoint.getName());
        System.out.println("Destination: " + endPoint.getName());
        System.out.println("------------------------------------");

        while (!queue.isEmpty()) {

            NodeWithDist current = queue.poll();

            System.out.println("\n------------------------------------");
            System.out.println("STEP " + step++);
            System.out.println("------------------------------------");

            System.out.println("Current node: " + current.node.getName());
            System.out.println("Current distance: " + current.dist);

            if (visited.contains(current.node)) {
                System.out.println("Node already visited. Skipping...");
                continue;
            }

            if (current.node.equals(endPoint)) {
                System.out.println("\nDESTINATION FOUND!");

                Map<String, Object> result = new HashMap<>();
                result.put("path",returnPath(endPoint, previous, destination));
                result.put("distance", current.dist);

                return result;
            }

            visited.add(current.node);

            System.out.println("Visiting neighbors:");

            for (Map.Entry<DijkstraNode, Double> entry
                    : current.node.getNeighbors().entrySet()) {

                DijkstraNode neighbor = entry.getKey();
                double weight = entry.getValue();

                System.out.println("\nChecking neighbor: " + neighbor.getName());
                System.out.println("Edge weight: " + weight);

                if (visited.contains(neighbor)) {
                    System.out.println("Already visited. Skipping...");
                    continue;
                }

                double newDist = current.dist + weight;

                System.out.println("Calculated distance: "+ current.dist + " + " + weight + " = " + newDist);

                double oldDist = destination.getOrDefault(neighbor, Double.MAX_VALUE);

                if (newDist < oldDist) {

                    System.out.println("New shortest distance found!");
                    System.out.println("New distance: " + newDist);

                    destination.put(neighbor, newDist);
                    previous.put(neighbor, current.node);

                    queue.add(new NodeWithDist(neighbor, newDist));

                    System.out.println("Added to priority queue.");
                }
            }

            System.out.println("\nVisited nodes:");
            visited.forEach(node -> System.out.print(node.getName() + ", "));

            System.out.println("\nCurrent distances:");

            destination.forEach((node, distance) -> System.out.print("[" + node.getName() + ": " + distance + "], "));
        }

        return null;
    }


    //---------------
    // Helper metoder
    //---------------

    private static List<String> returnPath(DijkstraNode endPoint, Map<DijkstraNode, DijkstraNode> previous, Map<DijkstraNode, Double> destination) {

        List<String> path = new ArrayList<>();

        DijkstraNode step = endPoint;

        while (step != null) {

            double distance = destination.get(step);

            String formatted = String.format("%s (%s)", step.getName(), distance);

            path.add(0, formatted);

            step = previous.get(step);
        }

        return path;
    }

    private static class NodeWithDist implements Comparable<NodeWithDist> {

        DijkstraNode node;
        double dist;

        public NodeWithDist(DijkstraNode node, double dist) {
            this.node = node;
            this.dist = dist;
        }

        @Override
        public int compareTo(NodeWithDist other) {
            return Double.compare(this.dist, other.dist);
        }
    }
}
