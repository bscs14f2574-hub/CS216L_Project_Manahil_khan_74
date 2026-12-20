# PindiGrid — Smart City Network Planner (CS 216L)

A Java console application developed in Eclipse IDE for CS 216L that models a city road network as a weighted undirected graph using Hashing, Graph Representations, BFS/DFS Traversal, Minimum Spanning Trees (Kruskal & Prim), Shortest Path (Dijkstra), and All-Pairs Shortest Path (Floyd-Warshall).

## Project Structure

PindiGrid/
├── data/
│   └── city.txt
├── screenshots/
│   ├── module0.PNG
│   ├── module1.PNG
│   ├── module2.PNG
│   ├── module3.PNG
│   ├── module4.PNG
│   ├── module5.PNG
│   └── module6.PNG
├── src/
│   └── cityplanner/
│       ├── CityGraph.java
│       ├── Edge.java
│       ├── EmergencyDispatch.java
│       ├── FibrePlanner.java
│       ├── FireStationPlanner.java
│       ├── Location.java
│       ├── LocationHashTable.java
│       ├── Main.java
│       ├── NetworkTraversal.java
│       └── package-info.java
├── .classpath
├── .project
└── README.md

## City Graph Overview (data/city.txt)
- Locations: 16 (including 4 hospitals: CMH_Hospital, Shifa_Hospital, PIMS_Hospital, DHA_Civic)
- Roads: 26 two-way weighted edges (km)

[DHA_Civic] ---7.2--- [CMH_Hospital] ---1.8--- [Nur_Khan_Gate] ---2.4--- [Saddar_Bazaar]
     |                      |                         |   \                  |
    4.8                    5.1                       3.8   5.1                2.1
     |                      |                         |     \                |
[Koral_Chowk] ---4.1--- [I8_Sector] ---3.4--- [Zero_Point] ---2.4--- [Committee_Chowk]
     |                      |                    |      \                 |
    5.4                    4.5                  2.7       2.8             4.6
     |                      |                    |          \             |
[Faizabad_Hub] -------- [PIMS_Hospital] ---1.7--- [Shifa_Hospital]   [G9_Markaz]
     |                      |                    |       |         \      |
    3.2                    2.2                  2.9     3.3         2.6    3.1
     |                      |                    |       |             \   |
[Fazaia_Campus] <====== [F8_Kachehri] <---2.0--- [Blue_Area] <---1.9--- [Centaurus_Mall]

## Modules Implemented
- Module 0 — Startup & Main Menu (Main.java): Loads data/city.txt, initializes the graph and hash table, and routes user input across Modules 1–6.
- Module 1 — Location Directory / Hashing (Location.java, LocationHashTable.java): Search, add, delete, collision/load-factor display, and hash-table inspection.
- Module 2 — City Map / Graph Representation (Edge.java, CityGraph.java): Summary statistics, adjacency list, adjacency matrix, and dynamic road add/remove operations.
- Module 3 — Network Check / BFS & DFS (NetworkTraversal.java): BFS/DFS traversal orders, connectivity check, and fewest-roads route lookup.
- Module 4 — Fibre Network Planner / MST (FibrePlanner.java): Kruskal's algorithm (Disjoint Set) and Prim's algorithm (Min-Heap) with total cable-length comparison.
- Module 5 — Emergency Dispatch / Dijkstra (EmergencyDispatch.java): Nearest hospital routing, road-closure rerouting, extra distance calculation, and unreachable checks.
- Module 6 — Fire Station Planner / Floyd-Warshall (FireStationPlanner.java): All-pairs shortest distance matrix (INF for unreachable pairs), path queries, and fire station recommendation.

## How to Run in Eclipse IDE
1. Open Eclipse IDE and select the PindiGrid project.
2. Confirm data/city.txt exists in the project root.
3. Open src/cityplanner/Main.java.
4. Right-click Main.java -> Run As -> Java Application.
5. Enter menu options 1–6 to test modules, or 0 to exit.

## Screenshots & Module Outputs
- [x] Module 0 — Main Menu & Startup
  ![Module 0](screenshots/module0.PNG)
- [x] Module 1 — Location Directory (Hashing)
  ![Module 1](screenshots/module1.PNG)
- [x] Module 2 — City Map (Graph)
  ![Module 2](screenshots/module2.PNG)
- [x] Module 3 — Network Check (BFS & DFS)
  ![Module 3](screenshots/module3.PNG)
- [x] Module 4 — Fibre Network Planner (Kruskal & Prim)
  ![Module 4](screenshots/module4.PNG)
- [x] Module 5 — Emergency Dispatch (Dijkstra)
  ![Module 5](screenshots/module5.PNG)
- [x] Module 6 — Fire Station Planner (Floyd-Warshall)
  ![Module 6](screenshots/module6.PNG)

## Time & Space Complexity
| Module / Algorithm | Time Complexity | Space Complexity |
| :--- | :--- | :--- |
| Module 1: Location Directory (Hash Table, avg) | O(1) lookup/insert/delete | O(V) |
| Module 2: City Map (Adjacency List & Matrix) | O(V + E) list / O(V^2) matrix | O(V^2) |
| Module 3: Network Check (BFS & DFS) | O(V + E) | O(V) |
| Module 4: Kruskal's MST (Disjoint Set) | O(E log E) | O(V + E) |
| Module 4: Prim's MST (Binary Min-Heap) | O(E log V) | O(V + E) |
| Module 5: Emergency Dispatch (Dijkstra) | O((V + E) log V) | O(V + E) |
| Module 6: Fire Station Planner (Floyd-Warshall) | O(V^3) | O(V^2) |

## GitHub Submission Checklist
- Repository named PindiGrid (public).
- Included: src/, data/city.txt, screenshots/, README.md, .project, .classpath.
- Excluded: bin/.