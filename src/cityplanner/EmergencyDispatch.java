package cityplanner;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;

public class EmergencyDispatch {

    private static class NodeDist {
        final int node;
        final double dist;

        NodeDist(int node, double dist) {
            this.node = node;
            this.dist = dist;
        }
    }

    public static class DispatchResult {
        public final int hospitalIdx;
        public final double distance;
        public final List<Integer> path;

        public DispatchResult(int hospitalIdx, double distance, List<Integer> path) {
            this.hospitalIdx = hospitalIdx;
            this.distance = distance;
            this.path = path;
        }

        public boolean isReachable() {
            return hospitalIdx != -1 && distance < CityGraph.INF && !path.isEmpty();
        }
    }

    private EmergencyDispatch() {
    }

    public static DispatchResult findNearestHospital(CityGraph graph, int targetIdx,
                                                       int closedFrom, int closedTo) {
        int n = graph.getLocationCount();
        if (!graph.isValidIndex(targetIdx)) {
            return new DispatchResult(-1, CityGraph.INF, Collections.emptyList());
        }

        double[] dist = new double[n];
        int[] parent = new int[n];
        Arrays.fill(dist, CityGraph.INF);
        Arrays.fill(parent, -1);

        PriorityQueue<NodeDist> pq = new PriorityQueue<>(Comparator.comparingDouble(nd -> nd.dist));
        dist[targetIdx] = 0.0;
        pq.offer(new NodeDist(targetIdx, 0.0));

        while (!pq.isEmpty()) {
            NodeDist curr = pq.poll();
            int u = curr.node;
            if (curr.dist > dist[u]) {
                continue;
            }

            for (Edge edge : graph.getAdjList().get(u)) {
                int v = edge.getTo();
                if (isClosedRoad(u, v, closedFrom, closedTo)) {
                    continue;
                }
                double newDist = dist[u] + edge.getDistance();
                if (newDist < dist[v]) {
                    dist[v] = newDist;
                    parent[v] = u;
                    pq.offer(new NodeDist(v, newDist));
                }
            }
        }

        int bestHospital = -1;
        double bestDist = CityGraph.INF;
        for (int i = 0; i < n; i++) {
            if (graph.getLocationByIndex(i).isHospital() && dist[i] < bestDist) {
                bestDist = dist[i];
                bestHospital = i;
            }
        }

        if (bestHospital == -1) {
            return new DispatchResult(-1, CityGraph.INF, Collections.emptyList());
        }

        // Reconstruct route from hospital -> ... -> emergency target
        List<Integer> path = new ArrayList<>();
        for (int at = bestHospital; at != -1; at = parent[at]) {
            path.add(at);
        }
        return new DispatchResult(bestHospital, bestDist, path);
    }

    private static boolean isClosedRoad(int u, int v, int closedFrom, int closedTo) {
        if (closedFrom == -1 || closedTo == -1) {
            return false;
        }
        return (u == closedFrom && v == closedTo) || (u == closedTo && v == closedFrom);
    }

    public static void dispatchWithClosureCheck(CityGraph graph, int targetIdx,
                                                 String closedFromName, String closedToName) {
        System.out.println("\n--- Emergency Dispatch (Dijkstra) ---");
        DispatchResult normal = findNearestHospital(graph, targetIdx, -1, -1);
        printResult(graph, "Normal Route", normal);

        Location fromLoc = graph.getLocationByName(closedFromName);
        Location toLoc = graph.getLocationByName(closedToName);
        if (fromLoc == null || toLoc == null) {
            System.out.println("Closure check skipped: one or both road endpoints not found.");
            return;
        }

        System.out.printf("Closing road temporarily: %s <-> %s%n", fromLoc.getName(), toLoc.getName());
        DispatchResult rerouted = findNearestHospital(graph, targetIdx, fromLoc.getIndex(), toLoc.getIndex());
        printResult(graph, "Rerouted Route", rerouted);

        if (normal.isReachable() && rerouted.isReachable()) {
            double extraKm = rerouted.distance - normal.distance;
            System.out.printf("Difference: %.2f km longer%n", extraKm);
        }
    }

    private static void printResult(CityGraph graph, String label, DispatchResult res) {
        if (!res.isReachable()) {
            System.out.println(label + ": Emergency location cannot be reached from any hospital.");
            return;
        }
        StringBuilder sb = new StringBuilder(label + ": ");
        for (int i = 0; i < res.path.size(); i++) {
            sb.append(graph.getLocationByIndex(res.path.get(i)).getName());
            if (i < res.path.size() - 1) {
                sb.append(" -> ");
            }
        }
        sb.append(String.format(" : %.2f km", res.distance));
        System.out.println(sb);
    }
}