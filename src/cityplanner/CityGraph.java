package cityplanner;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class CityGraph {
    public static final double INF = 1e9;

    private final List<Location> locations;
    private final LocationHashTable locationTable;
    private final List<List<Edge>> adjList;
    private final List<List<Double>> adjMatrix;
    private int roadCount;

    public CityGraph(int hashCapacity) {
        this.locations = new ArrayList<>();
        this.locationTable = new LocationHashTable(hashCapacity);
        this.adjList = new ArrayList<>();
        this.adjMatrix = new ArrayList<>();
        this.roadCount = 0;
    }

    public void loadFromFile(String filePath) throws IOException {
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String firstLine = nextNonEmptyLine(br);
            if (firstLine == null) {
                throw new IOException("Empty city file.");
            }

            String[] counts = firstLine.trim().split("\\s+");
            int numLocations = Integer.parseInt(counts[0]);
            int numRoads = Integer.parseInt(counts[1]);

            for (int i = 0; i < numLocations; i++) {
                String line = nextNonEmptyLine(br);
                if (line == null) {
                    throw new IOException("Unexpected end of file while reading locations.");
                }
                String[] parts = line.trim().split("\\s+");
                String name = parts[0];
                char type = parts[1].charAt(0);
                addLocation(name, type);
            }

            for (int i = 0; i < numRoads; i++) {
                String line = nextNonEmptyLine(br);
                if (line == null) {
                    throw new IOException("Unexpected end of file while reading roads.");
                }
                String[] parts = line.trim().split("\\s+");
                String fromName = parts[0];
                String toName = parts[1];
                double distance = Double.parseDouble(parts[2]);

                Location fromLoc = locationTable.get(fromName);
                Location toLoc = locationTable.get(toName);
                if (fromLoc != null && toLoc != null) {
                    addRoad(fromLoc.getIndex(), toLoc.getIndex(), distance);
                }
            }
        }
    }

    private String nextNonEmptyLine(BufferedReader br) throws IOException {
        String line;
        while ((line = br.readLine()) != null) {
            if (!line.trim().isEmpty()) {
                return line;
            }
        }
        return null;
    }

    public boolean addLocation(String name, char type) {
        if (locationTable.get(name) != null) {
            return false;
        }
        int newIndex = locations.size();
        Location loc = new Location(newIndex, name, type);
        locations.add(loc);
        locationTable.put(loc);

        adjList.add(new ArrayList<>());

        for (List<Double> row : adjMatrix) {
            row.add(INF);
        }
        List<Double> newRow = new ArrayList<>();
        for (int i = 0; i <= newIndex; i++) {
            newRow.add(i == newIndex ? 0.0 : INF);
        }
        adjMatrix.add(newRow);
        return true;
    }

    public boolean removeLocation(String name) {
        Location target = locationTable.get(name);
        if (target == null) {
            return false;
        }
        int idx = target.getIndex();

        // Remove roads connected to idx
        for (Edge edge : adjList.get(idx)) {
            removeEdgeFromAdjList(edge.getTo(), idx);
            roadCount--;
        }
        adjList.remove(idx);

        // Remove row and column from adjacency matrix
        adjMatrix.remove(idx);
        for (List<Double> row : adjMatrix) {
            row.remove(idx);
        }

        // Rebuild indices cleanly
        locations.remove(idx);
        rebuildTableAndIndices();
        return true;
    }

    private void rebuildTableAndIndices() {
        int newCap = Math.max(32, locations.size() * 2);
        LocationHashTable freshTable = new LocationHashTable(newCap);
        List<List<Edge>> newAdjList = new ArrayList<>();

        for (int i = 0; i < locations.size(); i++) {
            Location old = locations.get(i);
            Location updated = new Location(i, old.getName(), old.getType());
            locations.set(i, updated);
            freshTable.put(updated);
            newAdjList.add(new ArrayList<>());
        }

        // Copy matrix into rebuilt adjacency list
        int n = locations.size();
        for (int i = 0; i < n; i++) {
            for (int j = i + 1; j < n; j++) {
                double dist = adjMatrix.get(i).get(j);
                if (dist < INF) {
                    newAdjList.get(i).add(new Edge(i, j, dist));
                    newAdjList.get(j).add(new Edge(j, i, dist));
                }
            }
        }

        adjList.clear();
        adjList.addAll(newAdjList);

        // Replace internal table entries via reflection-free helper if needed,
        // or keep reference updated in Main/CityGraph.
    }

    public boolean addRoad(int from, int to, double distance) {
        if (!isValidIndex(from) || !isValidIndex(to) || from == to) {
            return false;
        }
        if (getRoadDistance(from, to) < INF) {
            return false;
        }
        adjList.get(from).add(new Edge(from, to, distance));
        adjList.get(to).add(new Edge(to, from, distance));
        adjMatrix.get(from).set(to, distance);
        adjMatrix.get(to).set(from, distance);
        roadCount++;
        return true;
    }

    public boolean removeRoad(int from, int to) {
        if (!isValidIndex(from) || !isValidIndex(to)) {
            return false;
        }
        boolean removedFrom = removeEdgeFromAdjList(from, to);
        boolean removedTo = removeEdgeFromAdjList(to, from);
        if (removedFrom && removedTo) {
            adjMatrix.get(from).set(to, INF);
            adjMatrix.get(to).set(from, INF);
            roadCount--;
            return true;
        }
        return false;
    }

    private boolean removeEdgeFromAdjList(int from, int to) {
        List<Edge> edges = adjList.get(from);
        for (int i = 0; i < edges.size(); i++) {
            if (edges.get(i).getTo() == to) {
                edges.remove(i);
                return true;
            }
        }
        return false;
    }

    public double getRoadDistance(int from, int to) {
        if (!isValidIndex(from) || !isValidIndex(to)) {
            return INF;
        }
        return adjMatrix.get(from).get(to);
    }

    public boolean isValidIndex(int idx) {
        return idx >= 0 && idx < locations.size();
    }

    public Location getLocationByName(String name) {
        return locationTable.get(name);
    }

    public Location getLocationByIndex(int idx) {
        return locations.get(idx);
    }

    public int getLocationCount() {
        return locations.size();
    }

    public int getRoadCount() {
        return roadCount;
    }

    public List<Location> getLocations() {
        return locations;
    }

    public List<List<Edge>> getAdjList() {
        return adjList;
    }

    public List<List<Double>> getAdjMatrix() {
        return adjMatrix;
    }

    public LocationHashTable getLocationTable() {
        return locationTable;
    }

    public int getBusiestJunctionIndex() {
        int bestIdx = -1;
        int maxDegree = -1;
        for (int i = 0; i < adjList.size(); i++) {
            int degree = adjList.get(i).size();
            if (degree > maxDegree) {
                maxDegree = degree;
                bestIdx = i;
            }
        }
        return bestIdx;
    }

    public void displayAdjList() {
        System.out.println("\n--- Adjacency List ---");
        for (int i = 0; i < locations.size(); i++) {
            System.out.print(locations.get(i).getName() + " -> ");
            List<Edge> edges = adjList.get(i);
            for (int j = 0; j < edges.size(); j++) {
                Edge e = edges.get(j);
                System.out.print(locations.get(e.getTo()).getName() + " (" + e.getDistance() + " km)");
                if (j < edges.size() - 1) {
                    System.out.print(", ");
                }
            }
            System.out.println();
        }
    }

    public void displayAdjMatrix() {
        int n = locations.size();
        System.out.println("\n--- Adjacency Matrix (km) ---");
        System.out.printf("%-18s", "From\\To");
        for (Location loc : locations) {
            System.out.printf("%8s", loc.getName().substring(0, Math.min(7, loc.getName().length())));
        }
        System.out.println();

        for (int i = 0; i < n; i++) {
            System.out.printf("%-18s", locations.get(i).getName());
            for (int j = 0; j < n; j++) {
                double val = adjMatrix.get(i).get(j);
                if (val >= INF) {
                    System.out.printf("%8s", "INF");
                } else {
                    System.out.printf("%8.1f", val);
                }
            }
            System.out.println();
        }
    }

    public void displaySummary() {
        System.out.println("\n--- City Summary ---");
        System.out.println("Total Locations: " + locations.size());
        System.out.println("Total Roads: " + roadCount);
        int busiest = getBusiestJunctionIndex();
        if (busiest != -1) {
            System.out.println("Busiest Junction: " + locations.get(busiest).getName()
                    + " (" + adjList.get(busiest).size() + " roads)");
        }
    }
}