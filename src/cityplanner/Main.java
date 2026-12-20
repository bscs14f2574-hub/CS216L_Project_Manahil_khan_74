package cityplanner;

import java.io.IOException;
import java.util.List;
import java.util.Scanner;

public class Main {
    private static final String DEFAULT_FILE = "data/city.txt";

    public static void main(String[] args) {
        CityGraph graph = new CityGraph(32);

        try {
            graph.loadFromFile(DEFAULT_FILE);
            System.out.println("Loaded " + DEFAULT_FILE + " successfully.");
        } catch (IOException e) {
            System.out.println("Could not load " + DEFAULT_FILE + ": " + e.getMessage());
            System.out.println("Starting with an empty graph.");
        }

        try (Scanner scanner = new Scanner(System.in)) {
            int choice;
            do {
                printMenu();
                choice = readInt(scanner, "Enter your choice: ");

                switch (choice) {
                    case 1 -> handleModule1(scanner, graph);
                    case 2 -> handleModule2(scanner, graph);
                    case 3 -> handleModule3(scanner, graph);
                    case 4 -> handleModule4(scanner, graph);
                    case 5 -> handleModule5(scanner, graph);
                    case 6 -> handleModule6(scanner, graph);
                    case 0 -> System.out.println("Exiting PindiGrid. Goodbye!");
                    default -> System.out.println("Invalid choice. Please select 0 to 6.");
                }
            } while (choice != 0);
        }
    }

    private static void printMenu() {
        System.out.println("\n================ PindiGrid Main Menu ================");
        System.out.println("1. Module 1: Location Directory (Hashing)");
        System.out.println("2. Module 2: City Map (Graph Representation)");
        System.out.println("3. Module 3: Network Check (BFS & DFS)");
        System.out.println("4. Module 4: Fibre Network Planner (Kruskal & Prim)");
        System.out.println("5. Module 5: Emergency Dispatch (Dijkstra)");
        System.out.println("6. Module 6: Fire Station Planner (Floyd-Warshall)");
        System.out.println("0. Exit");
    }

    private static void handleModule1(Scanner scanner, CityGraph graph) {
        System.out.println("\n--- Module 1: Location Directory ---");
        System.out.println("a) Search location   b) Add location   c) Delete location   d) Display hash table");
        String op = scanner.nextLine().trim().toLowerCase();

        switch (op) {
            case "a" -> {
                String name = readLine(scanner, "Enter location name: ");
                Location loc = graph.getLocationByName(name);
                if (loc == null) {
                    System.out.println("Location not found.");
                } else {
                    System.out.println("Name: " + loc.getName());
                    System.out.println("Type: " + (loc.isHospital() ? "Hospital (H)" : "Normal (N)"));
                    System.out.print("Connected roads: ");
                    List<Edge> edges = graph.getAdjList().get(loc.getIndex());
                    if (edges.isEmpty()) {
                        System.out.println("None");
                    } else {
                        for (int i = 0; i < edges.size(); i++) {
                            Edge e = edges.get(i);
                            System.out.print(graph.getLocationByIndex(e.getTo()).getName()
                                    + " (" + e.getDistance() + " km)");
                            if (i < edges.size() - 1) {
                                System.out.print(", ");
                            }
                        }
                        System.out.println();
                    }
                }
            }
            case "b" -> {
                String name = readLine(scanner, "Enter new location name: ");
                String typeStr = readLine(scanner, "Enter type (H for hospital, N for normal): ").trim().toUpperCase();
                char type = typeStr.isEmpty() ? 'N' : typeStr.charAt(0);
                if (graph.addLocation(name, type)) {
                    System.out.println("Location added.");
                } else {
                    System.out.println("Could not add location (maybe duplicate name).");
                }
            }
            case "c" -> {
                String name = readLine(scanner, "Enter location name to delete: ");
                if (graph.removeLocation(name)) {
                    System.out.println("Location removed.");
                } else {
                    System.out.println("Location not found.");
                }
            }
            case "d" -> graph.getLocationTable().displayTable();
            default -> System.out.println("Invalid option.");
        }
    }

    private static void handleModule2(Scanner scanner, CityGraph graph) {
        System.out.println("\n--- Module 2: City Map ---");
        graph.displaySummary();
        graph.displayAdjList();
        graph.displayAdjMatrix();

        System.out.println("\n1) Add road   2) Remove road   0) Back");
        int op = readInt(scanner, "Option: ");
        if (op == 1) {
            Location from = graph.getLocationByName(readLine(scanner, "From location: "));
            Location to = graph.getLocationByName(readLine(scanner, "To location: "));
            double dist = readDouble(scanner, "Distance (km): ");
            if (from != null && to != null && graph.addRoad(from.getIndex(), to.getIndex(), dist)) {
                System.out.println("Road added.");
            } else {
                System.out.println("Could not add road.");
            }
        } else if (op == 2) {
            Location from = graph.getLocationByName(readLine(scanner, "From location: "));
            Location to = graph.getLocationByName(readLine(scanner, "To location: "));
            if (from != null && to != null && graph.removeRoad(from.getIndex(), to.getIndex())) {
                System.out.println("Road removed.");
            } else {
                System.out.println("Could not remove road.");
            }
        }
    }

    private static void handleModule3(Scanner scanner, CityGraph graph) {
        Location start = graph.getLocationByName(readLine(scanner, "Start location: "));
        Location end = graph.getLocationByName(readLine(scanner, "Destination for fewest roads: "));
        int startIdx = start != null ? start.getIndex() : -1;
        int endIdx = end != null ? end.getIndex() : -1;
        NetworkTraversal.displayTraversalReport(graph, startIdx, endIdx);
    }

    private static void handleModule4(Scanner scanner, CityGraph graph) {
        Location office = graph.getLocationByName(readLine(scanner, "Central office location for Prim: "));
        int officeIdx = office != null ? office.getIndex() : 0;
        FibrePlanner.compareAlgorithms(graph, officeIdx);
    }

    private static void handleModule5(Scanner scanner, CityGraph graph) {
        Location emergency = graph.getLocationByName(readLine(scanner, "Emergency location: "));
        if (emergency == null) {
            System.out.println("Location not found.");
            return;
        }
        String closedFrom = readLine(scanner, "Closed road - From location: ");
        String closedTo = readLine(scanner, "Closed road - To location: ");
        EmergencyDispatch.dispatchWithClosureCheck(graph, emergency.getIndex(), closedFrom, closedTo);
    }

    private static void handleModule6(Scanner scanner, CityGraph graph) {
        Location from = graph.getLocationByName(readLine(scanner, "From location for shortest path: "));
        Location to = graph.getLocationByName(readLine(scanner, "To location for shortest path: "));
        int fromIdx = from != null ? from.getIndex() : -1;
        int toIdx = to != null ? to.getIndex() : -1;
        FireStationPlanner.runAndDisplayReport(graph, fromIdx, toIdx);
    }

    private static String readLine(Scanner scanner, String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    private static int readInt(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid integer.");
            }
        }
    }

    private static double readDouble(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            try {
                return Double.parseDouble(line);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }
}