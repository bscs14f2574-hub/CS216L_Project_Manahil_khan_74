package cityplanner;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

public class NetworkTraversal {

    private NetworkTraversal() {
    }

    public static List<Integer> bfsOrder(CityGraph graph, int startIdx) {
        int n = graph.getLocationCount();
        List<Integer> order = new ArrayList<>();
        if (!graph.isValidIndex(startIdx)) {
            return order;
        }

        boolean[] visited = new boolean[n];
        Queue<Integer> queue = new LinkedList<>();

        visited[startIdx] = true;
        queue.offer(startIdx);

        while (!queue.isEmpty()) {
            int current = queue.poll();
            order.add(current);

            for (Edge edge : graph.getAdjList().get(current)) {
                int next = edge.getTo();
                if (!visited[next]) {
                    visited[next] = true;
                    queue.offer(next);
                }
            }
        }
        return order;
    }

    public static List<Integer> dfsOrder(CityGraph graph, int startIdx) {
        int n = graph.getLocationCount();
        List<Integer> order = new ArrayList<>();
        if (!graph.isValidIndex(startIdx)) {
            return order;
        }

        boolean[] visited = new boolean[n];
        dfsHelper(graph, startIdx, visited, order);
        return order;
    }

    private static void dfsHelper(CityGraph graph, int current, boolean[] visited, List<Integer> order) {
        visited[current] = true;
        order.add(current);

        for (Edge edge : graph.getAdjList().get(current)) {
            int next = edge.getTo();
            if (!visited[next]) {
                dfsHelper(graph, next, visited, order);
            }
        }
    }

    public static List<List<Integer>> getConnectedComponents(CityGraph graph) {
        int n = graph.getLocationCount();
        boolean[] visited = new boolean[n];
        List<List<Integer>> components = new ArrayList<>();

        for (int i = 0; i < n; i++) {
            if (!visited[i]) {
                List<Integer> component = new ArrayList<>();
                Queue<Integer> queue = new LinkedList<>();
                visited[i] = true;
                queue.offer(i);

                while (!queue.isEmpty()) {
                    int current = queue.poll();
                    component.add(current);

                    for (Edge edge : graph.getAdjList().get(current)) {
                        int next = edge.getTo();
                        if (!visited[next]) {
                            visited[next] = true;
                            queue.offer(next);
                        }
                    }
                }
                components.add(component);
            }
        }
        return components;
    }

    public static boolean isConnected(CityGraph graph) {
        return graph.getLocationCount() <= 1 || getConnectedComponents(graph).size() == 1;
    }

    public static List<Integer> fewestRoadsPath(CityGraph graph, int startIdx, int endIdx) {
        int n = graph.getLocationCount();
        if (!graph.isValidIndex(startIdx) || !graph.isValidIndex(endIdx)) {
            return Collections.emptyList();
        }

        int[] parent = new int[n];
        Arrays.fill(parent, -1);
        boolean[] visited = new boolean[n];
        Queue<Integer> queue = new LinkedList<>();

        visited[startIdx] = true;
        queue.offer(startIdx);

        boolean found = false;
        while (!queue.isEmpty()) {
            int current = queue.poll();
            if (current == endIdx) {
                found = true;
                break;
            }

            for (Edge edge : graph.getAdjList().get(current)) {
                int next = edge.getTo();
                if (!visited[next]) {
                    visited[next] = true;
                    parent[next] = current;
                    queue.offer(next);
                }
            }
        }

        if (!found) {
            return Collections.emptyList();
        }

        List<Integer> path = new ArrayList<>();
        for (int at = endIdx; at != -1; at = parent[at]) {
            path.add(at);
        }
        Collections.reverse(path);
        return path;
    }

    public static void displayTraversalReport(CityGraph graph, int startIdx, int endIdx) {
        if (!graph.isValidIndex(startIdx)) {
            System.out.println("Invalid start location.");
            return;
        }

        System.out.println("\n--- Network Check (BFS & DFS) ---");
        printIndices(graph, "BFS Order", bfsOrder(graph, startIdx));
        printIndices(graph, "DFS Order", dfsOrder(graph, startIdx));

        List<List<Integer>> components = getConnectedComponents(graph);
        if (components.size() <= 1) {
            System.out.println("Connectivity: Whole city IS connected.");
        } else {
            System.out.println("Connectivity: Whole city is NOT connected (" + components.size() + " separate areas):");
            for (int i = 0; i < components.size(); i++) {
                printIndices(graph, "Area " + (i + 1), components.get(i));
            }
        }

        if (graph.isValidIndex(endIdx)) {
            List<Integer> path = fewestRoadsPath(graph, startIdx, endIdx);
            if (path.isEmpty()) {
                System.out.println("Fewest roads: No route between "
                        + graph.getLocationByIndex(startIdx).getName() + " and "
                        + graph.getLocationByIndex(endIdx).getName() + ".");
            } else {
                System.out.println("Fewest roads needed: " + (path.size() - 1));
                printIndices(graph, "Route", path);
            }
        }
    }

    private static void printIndices(CityGraph graph, String label, List<Integer> indices) {
        System.out.print(label + ": ");
        for (int i = 0; i < indices.size(); i++) {
            System.out.print(graph.getLocationByIndex(indices.get(i)).getName());
            if (i < indices.size() - 1) {
                System.out.print(" -> ");
            }
        }
        System.out.println();
    }
}