package cityplanner;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class FireStationPlanner {

    private FireStationPlanner() {
    }

    public static void runAndDisplayReport(CityGraph graph, int fromIdx, int toIdx) {
        int n = graph.getLocationCount();
        if (n == 0) {
            System.out.println("No locations in the city.");
            return;
        }

        double[][] dist = new double[n][n];
        int[][] next = new int[n][n];

        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                double d = graph.getAdjMatrix().get(i).get(j);
                dist[i][j] = d;
                if (i != j && d < CityGraph.INF) {
                    next[i][j] = j;
                } else {
                    next[i][j] = -1;
                }
            }
        }

        for (int k = 0; k < n; k++) {
            for (int i = 0; i < n; i++) {
                if (dist[i][k] >= CityGraph.INF) {
                    continue;
                }
                for (int j = 0; j < n; j++) {
                    if (dist[k][j] < CityGraph.INF && dist[i][k] + dist[k][j] < dist[i][j]) {
                        dist[i][j] = dist[i][k] + dist[k][j];
                        next[i][j] = next[i][k];
                    }
                }
            }
        }

        printDistanceTable(graph, dist);

        if (graph.isValidIndex(fromIdx) && graph.isValidIndex(toIdx)) {
            printShortestPath(graph, dist, next, fromIdx, toIdx);
        }

        recommendFireStation(graph, dist);
    }

    private static void printDistanceTable(CityGraph graph, double[][] dist) {
        int n = graph.getLocationCount();
        System.out.println("\n--- Floyd-Warshall All-Pairs Shortest Distance Table (km) ---");
        System.out.printf("%-18s", "From\\To");
        for (Location loc : graph.getLocations()) {
            System.out.printf("%8s", loc.getName().substring(0, Math.min(7, loc.getName().length())));
        }
        System.out.println();

        for (int i = 0; i < n; i++) {
            System.out.printf("%-18s", graph.getLocationByIndex(i).getName());
            for (int j = 0; j < n; j++) {
                if (dist[i][j] >= CityGraph.INF) {
                    System.out.printf("%8s", "INF");
                } else {
                    System.out.printf("%8.1f", dist[i][j]);
                }
            }
            System.out.println();
        }
    }

    private static void printShortestPath(CityGraph graph, double[][] dist, int[][] next,
                                           int fromIdx, int toIdx) {
        System.out.println("\n--- Shortest Path Query ---");
        if (dist[fromIdx][toIdx] >= CityGraph.INF || next[fromIdx][toIdx] == -1 && fromIdx != toIdx) {
            System.out.println("No route between " + graph.getLocationByIndex(fromIdx).getName()
                    + " and " + graph.getLocationByIndex(toIdx).getName() + ".");
            return;
        }

        List<Integer> path = new ArrayList<>();
        int curr = fromIdx;
        path.add(curr);
        while (curr != toIdx) {
            curr = next[curr][toIdx];
            if (curr == -1) {
                System.out.println("No route available.");
                return;
            }
            path.add(curr);
        }

        for (int i = 0; i < path.size(); i++) {
            System.out.print(graph.getLocationByIndex(path.get(i)).getName());
            if (i < path.size() - 1) {
                System.out.print(" -> ");
            }
        }
        System.out.printf(" : %.2f km%n", dist[fromIdx][toIdx]);
    }

    private static void recommendFireStation(CityGraph graph, double[][] dist) {
        int n = graph.getLocationCount();
        int bestIdx = -1;
        double bestEccentricity = CityGraph.INF;

        for (int i = 0; i < n; i++) {
            double maxDist = 0.0;
            boolean reachableAll = true;
            for (int j = 0; j < n; j++) {
                if (dist[i][j] >= CityGraph.INF) {
                    reachableAll = false;
                    break;
                }
                if (dist[i][j] > maxDist) {
                    maxDist = dist[i][j];
                }
            }
            if (reachableAll && maxDist < bestEccentricity) {
                bestEccentricity = maxDist;
                bestIdx = i;
            }
        }

        System.out.println("\n--- Fire Station Recommendation ---");
        if (bestIdx == -1) {
            System.out.println("No single location can reach all other locations.");
        } else {
            System.out.printf("Recommended Location: %s (farthest distance to any location: %.2f km)%n",
                    graph.getLocationByIndex(bestIdx).getName(), bestEccentricity);
        }
    }
}