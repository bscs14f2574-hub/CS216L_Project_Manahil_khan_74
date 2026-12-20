package cityplanner;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class FibrePlanner {

    private static class DisjointSet {
        private final int[] parent;
        private final int[] rank;

        DisjointSet(int n) {
            parent = new int[n];
            rank = new int[n];
            for (int i = 0; i < n; i++) {
                parent[i] = i;
                rank[i] = 0;
            }
        }

        int find(int x) {
            if (parent[x] != x) {
                parent[x] = find(parent[x]);
            }
            return parent[x];
        }

        boolean union(int a, int b) {
            int rootA = find(a);
            int rootB = find(b);
            if (rootA == rootB) {
                return false;
            }
            if (rank[rootA] < rank[rootB]) {
                parent[rootA] = rootB;
            } else if (rank[rootA] > rank[rootB]) {
                parent[rootB] = rootA;
            } else {
                parent[rootB] = rootA;
                rank[rootA]++;
            }
            return true;
        }
    }

    private static class MinHeap {
        private final List<Edge> heap = new ArrayList<>();

        boolean isEmpty() {
            return heap.isEmpty();
        }

        void push(Edge edge) {
            heap.add(edge);
            siftUp(heap.size() - 1);
        }

        Edge pop() {
            Edge min = heap.get(0);
            Edge last = heap.remove(heap.size() - 1);
            if (!heap.isEmpty()) {
                heap.set(0, last);
                siftDown(0);
            }
            return min;
        }

        private void siftUp(int idx) {
            while (idx > 0) {
                int parent = (idx - 1) / 2;
                if (heap.get(idx).compareTo(heap.get(parent)) < 0) {
                    Collections.swap(heap, idx, parent);
                    idx = parent;
                } else {
                    break;
                }
            }
        }

        private void siftDown(int idx) {
            int n = heap.size();
            while (true) {
                int smallest = idx;
                int left = 2 * idx + 1;
                int right = 2 * idx + 2;

                if (left < n && heap.get(left).compareTo(heap.get(smallest)) < 0) {
                    smallest = left;
                }
                if (right < n && heap.get(right).compareTo(heap.get(smallest)) < 0) {
                    smallest = right;
                }
                if (smallest != idx) {
                    Collections.swap(heap, idx, smallest);
                    idx = smallest;
                } else {
                    break;
                }
            }
        }
    }

    private FibrePlanner() {
    }

    public static double runKruskal(CityGraph graph) {
        int n = graph.getLocationCount();
        List<Edge> uniqueEdges = new ArrayList<>();

        for (int i = 0; i < n; i++) {
            for (Edge e : graph.getAdjList().get(i)) {
                if (e.getFrom() < e.getTo()) {
                    uniqueEdges.add(e);
                }
            }
        }

        Collections.sort(uniqueEdges);
        DisjointSet ds = new DisjointSet(n);

        System.out.println("\n--- Kruskal's Algorithm (Disjoint Set / Union-Find) ---");
        double totalLength = 0.0;
        int accepted = 0;

        for (Edge e : uniqueEdges) {
            String fromName = graph.getLocationByIndex(e.getFrom()).getName();
            String toName = graph.getLocationByIndex(e.getTo()).getName();

            if (ds.union(e.getFrom(), e.getTo())) {
                accepted++;
                totalLength += e.getDistance();
                System.out.printf("ACCEPTED: %s -- %s (%.2f km) - Connects two components%n",
                        fromName, toName, e.getDistance());
            } else {
                System.out.printf("REJECTED: %s -- %s (%.2f km) - Would form a cycle%n",
                        fromName, toName, e.getDistance());
            }
        }

        if (accepted < n - 1) {
            System.out.println("Warning: Graph is disconnected; MST spans only " + (accepted + 1) + " locations.");
        }
        System.out.printf("Kruskal Total Cable Length: %.2f km%n", totalLength);
        return totalLength;
    }

    public static double runPrim(CityGraph graph, int startIdx) {
        int n = graph.getLocationCount();
        if (!graph.isValidIndex(startIdx)) {
            System.out.println("Invalid central office location.");
            return 0.0;
        }

        boolean[] visited = new boolean[n];
        MinHeap heap = new MinHeap();
        List<Edge> selected = new ArrayList<>();

        visited[startIdx] = true;
        for (Edge e : graph.getAdjList().get(startIdx)) {
            heap.push(e);
        }

        double totalLength = 0.0;
        while (!heap.isEmpty() && selected.size() < n - 1) {
            Edge edge = heap.pop();
            int next = edge.getTo();
            if (visited[next]) {
                continue;
            }
            visited[next] = true;
            selected.add(edge);
            totalLength += edge.getDistance();

            for (Edge outgoing : graph.getAdjList().get(next)) {
                if (!visited[outgoing.getTo()]) {
                    heap.push(outgoing);
                }
            }
        }

        System.out.println("\n--- Prim's Algorithm (Min-Heap, Central Office: "
                + graph.getLocationByIndex(startIdx).getName() + ") ---");
        for (Edge e : selected) {
            System.out.printf("SELECTED: %s -- %s (%.2f km)%n",
                    graph.getLocationByIndex(e.getFrom()).getName(),
                    graph.getLocationByIndex(e.getTo()).getName(),
                    e.getDistance());
        }
        if (selected.size() < n - 1) {
            System.out.println("Warning: Graph is disconnected; MST is incomplete.");
        }
        System.out.printf("Prim Total Cable Length: %.2f km%n", totalLength);
        return totalLength;
    }

    public static void compareAlgorithms(CityGraph graph, int centralOfficeIdx) {
        double kruskalTotal = runKruskal(graph);
        double primTotal = runPrim(graph, centralOfficeIdx);
        System.out.printf("Comparison -> Kruskal: %.2f km | Prim: %.2f km%n", kruskalTotal, primTotal);
    }
}