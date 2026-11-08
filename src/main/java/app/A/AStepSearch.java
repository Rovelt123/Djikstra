package app.A;

import java.util.*;

/**
 * Denne del er kodet med AI, blot som visualisering
 * Samme A*-algoritme som A.findShortestPath, men delt op så den kan køres
 * ét step ad gangen. Ét step = tag den node med lavest fCost ud af køen,
 * marker den som visited og afsøg dens naboer.
 *
 * Bruger grid, heuristic og NodeWithDist direkte fra A, og ANode som den er.
 */
public class AStepSearch {

    public static final int START_ROW = 0;
    public static final int START_COL = 0;

    private final ANode[][] nodes = new ANode[A.rows][A.cols];
    private final ANode startNode;
    private ANode destination;

    private final Map<ANode, Integer> dist = new HashMap<>();
    private final Map<ANode, ANode> prev = new HashMap<>();
    private final Set<ANode> visited = new LinkedHashSet<>(); // husker rækkefølgen
    private final PriorityQueue<A.NodeWithDist> priorityQueue = new PriorityQueue<>();

    private ANode currentNode;
    private int steps;
    private boolean finished;
    private boolean found;
    private List<ANode> path = new ArrayList<>();

    public AStepSearch(int destRow, int destCol) {
        // Bygger noder og naboer præcis som i A.main
        for (int row = 0; row < A.rows; row++) {
            for (int col = 0; col < A.cols; col++) {
                if (A.grid[row][col] == 0) {
                    nodes[row][col] = new ANode(row, col);
                }
            }
        }
        int[][] directions = {{0,1}, {0,-1}, {1,0}, {-1,0}};
        for (int row = 0; row < A.rows; row++) {
            for (int col = 0; col < A.cols; col++) {
                if (nodes[row][col] == null) continue;
                for (int[] direction : directions) {
                    int x = row + direction[0], y = col + direction[1];
                    if (x >= 0 && x < A.rows && y >= 0 && y < A.cols && nodes[x][y] != null) {
                        nodes[row][col].addNeighbor(nodes[x][y]);
                    }
                }
            }
        }
        startNode = nodes[START_ROW][START_COL];
        reset(destRow, destCol);
    }

    /** Er cellen en gyldig destination? (inde i gridet, åben og ikke start) */
    public static boolean isValidDestination(int row, int col) {
        return row >= 0 && row < A.rows && col >= 0 && col < A.cols
                && A.grid[row][col] == 0
                && !(row == START_ROW && col == START_COL);
    }

    /** Nulstiller søgningen med en (evt. ny) destination. */
    public synchronized void reset(int destRow, int destCol) {
        if (!isValidDestination(destRow, destCol)) {
            throw new IllegalArgumentException("Ugyldig destination: (" + destRow + "," + destCol + ")");
        }
        destination = nodes[destRow][destCol];
        dist.clear();
        prev.clear();
        visited.clear();
        priorityQueue.clear();
        path = new ArrayList<>();
        currentNode = null;
        steps = 0;
        finished = false;
        found = false;

        priorityQueue.add(new A.NodeWithDist(startNode, 0, A.heuristic(startNode, destination)));
        dist.put(startNode, 0);
    }

    /** Udfører ét step. Returnerer false hvis søgningen allerede var færdig. */
    public synchronized boolean step() {
        if (finished) return false;

        while (!priorityQueue.isEmpty()) {
            A.NodeWithDist current = priorityQueue.poll();
            if (visited.contains(current.node)) continue; // gammel kø-indgang, ikke et rigtigt step

            currentNode = current.node;
            visited.add(current.node);
            steps++;

            if (current.node.equals(destination)) {
                finished = true;
                found = true;
                path = buildPath();
                return true;
            }

            for (ANode nextNode : current.node.getNeighbors()) {
                if (visited.contains(nextNode)) continue;

                int newDist = current.gCost + 1;
                if (newDist < dist.getOrDefault(nextNode, Integer.MAX_VALUE)) {
                    dist.put(nextNode, newDist);
                    prev.put(nextNode, current.node);
                    priorityQueue.add(new A.NodeWithDist(nextNode, newDist, A.heuristic(nextNode, destination)));
                }
            }
            return true;
        }

        // Køen er tom og destinationen er ikke nået
        finished = true;
        currentNode = null;
        return true;
    }

    private List<ANode> buildPath() {
        LinkedList<ANode> result = new LinkedList<>();
        ANode step = destination;
        while (step != null) {
            result.addFirst(step);
            step = prev.get(step);
        }
        return result;
    }

    // ---------- Data til konsol og browser ----------

    public record Cell(int row, int col, int g, int h, int f) {}

    public record State(int[][] grid, int[] start, int[] destination, int[] current,
                        List<Cell> visited, List<Cell> frontier, List<int[]> path,
                        int steps, boolean finished, boolean found, boolean consoleControl) {}

    private Cell toCell(ANode node) {
        int g = dist.getOrDefault(node, 0);
        int h = A.heuristic(node, destination);
        return new Cell(node.getRow(), node.getCol(), g, h, g + h);
    }

    public synchronized State getState(boolean consoleControl) {
        List<Cell> visitedCells = new ArrayList<>();
        for (ANode node : visited) visitedCells.add(toCell(node));

        // Frontier = noder der er afsøgt (ligger i køen) men ikke visited endnu
        Set<ANode> frontierNodes = new LinkedHashSet<>();
        for (A.NodeWithDist entry : priorityQueue) {
            if (!visited.contains(entry.node)) frontierNodes.add(entry.node);
        }
        List<Cell> frontierCells = new ArrayList<>();
        for (ANode node : frontierNodes) frontierCells.add(toCell(node));

        List<int[]> pathCells = new ArrayList<>();
        for (ANode node : path) pathCells.add(new int[]{node.getRow(), node.getCol()});

        return new State(
                A.grid,
                new int[]{START_ROW, START_COL},
                new int[]{destination.getRow(), destination.getCol()},
                currentNode == null ? null : new int[]{currentNode.getRow(), currentNode.getCol()},
                visitedCells, frontierCells, pathCells,
                steps, finished, found, consoleControl);
    }

    /** Kort beskrivelse af seneste step til konsollen. */
    public synchronized String describeLastStep() {
        if (steps == 0) return "Ingen steps taget endnu.";
        StringBuilder sb = new StringBuilder();
        if (currentNode != null) {
            Cell c = toCell(currentNode);
            sb.append("Step ").append(steps).append(": besøger (").append(c.row()).append(",").append(c.col())
              .append(")  g=").append(c.g()).append(" h=").append(c.h()).append(" f=").append(c.f());
        }
        if (finished) {
            if (found) {
                List<String> p = new ArrayList<>();
                for (ANode n : path) p.add("(" + n.getRow() + "," + n.getCol() + ")");
                sb.append("\nDestination fundet! Korteste vej: ").append(p)
                  .append("\nAntal skridt: ").append(path.size() - 1);
            } else {
                sb.append("\nKøen er tom - der findes ingen vej til destinationen.");
            }
        }
        return sb.toString();
    }

    public synchronized boolean isFinished() { return finished; }

    public synchronized int[] getDestination() {
        return new int[]{destination.getRow(), destination.getCol()};
    }
}
