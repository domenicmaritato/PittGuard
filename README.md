# PittGuard

PittGuard is a Java-based network analysis tool that models computer networks as graphs and evaluates network vulnerability and patch distribution using graph traversal and shortest-path algorithms.

The project implements two graph algorithms to analyze how vulnerabilities propagate through a network and how efficiently security patches can reach vulnerable nodes.

## Features

- **Network Modeling:** Represents computer networks using adjacency lists, with support for directed and undirected graphs.
- **Vulnerability Analysis:** Tracks vulnerable and non-vulnerable nodes throughout the network.
- **Infection Path Analysis:** Uses Breadth-First Search (BFS) to determine the minimum number of connections between vulnerable nodes.
- **Patch Distribution Analysis:** Uses Dijkstra's shortest-path algorithm to calculate minimum transmission costs from a secure patch server.
- **Weighted Connections:** Incorporates network latency and encryption levels into edge-cost calculations.
- **Unreachable Node Detection:** Identifies vulnerable nodes that cannot be reached by the patch server.

## Algorithms & Data Structures

| Algorithm / Structure | Application |
|---|---|
| Breadth-First Search | Minimum-hop path analysis |
| Dijkstra's Algorithm | Minimum-cost path calculation |
| Adjacency Lists | Graph representation |
| HashMaps | Node metadata and distance tracking |
| Priority Queues | Efficient shortest-path selection |
| HashSets | Tracking processed nodes |

## Implementation

The application is written in Java and uses standard Java collections to implement its graph algorithms.

Network data is loaded from an input file containing node information and edge attributes. Command-line arguments determine which analysis is performed.

### Infection Analysis

The infection mode performs BFS while restricting traversal to vulnerable nodes. It calculates the minimum number of edges required to reach a destination node.

### Patch Distribution Analysis

The patch mode runs Dijkstra's algorithm from a designated secure server. Edge weights are calculated using network latency and encryption level:

`cost = latency * (1 + (3 - encryption) / 10.0)`

After calculating shortest paths, the application determines the maximum minimum transmission cost among all vulnerable nodes.

## Running the Application

Compile:

```bash
javac PittGuard.java
```

Run infection analysis:

```bash
java PittGuard --mode infect --input input.txt --src A --dst B
```

Run patch distribution analysis:

```bash
java PittGuard --mode patch --input input.txt --server SERVER
```

Add `--directed` when working with a directed network.

## Technologies

- Java
- Graph Theory
- Breadth-First Search
- Dijkstra's Algorithm
- Java Collections Framework
- Command-Line Argument Parsing

## Project Structure

```text
PittGuard/
├── PittGuard.java
├── TestFiles/
└── README.md
```

---

Developed as part of coursework at the University of Pittsburgh.
