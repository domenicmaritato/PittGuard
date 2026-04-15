import java.util.*;
import java.io.*;

public class PittGuard {

    public static void main(String[] args) throws Exception {

        // grab all the command line stuff
        String mode = null;
        String fileName = null;
        String startNode = null;
        String endNode = null;
        String serverNode = null;
        boolean directed = false;

        int i = 0;
        while (i < args.length) {
            if (args[i].equals("--mode")) {
                mode = args[i + 1];
                i += 2;
            } else if (args[i].equals("--input")) {
                fileName = args[i + 1];
                i += 2;
            } else if (args[i].equals("--src")) {
                startNode = args[i + 1];
                i += 2;
            } else if (args[i].equals("--dst")) {
                endNode = args[i + 1];
                i += 2;
            } else if (args[i].equals("--server")) {
                serverNode = args[i + 1];
                i += 2;
            } else if (args[i].equals("--directed")) {
                directed = true;
                i++;
            } else {
                i++;
            }
        }

        if (mode == null || fileName == null) {
            System.err.println("Error: missing --mode or --input");
            System.exit(1);
        }

        // open the file
        Scanner sc = new Scanner(new File(fileName));

        // skip blank lines and comments to get the node count
        int numNodes = 0;
        while (sc.hasNextLine()) {
            String line = sc.nextLine().trim();
            if (!line.isEmpty() && !line.startsWith("#")) {
                numNodes = Integer.parseInt(line);
                break;
            }
        }

        // hackable = true means the node is vulnerable
        HashMap<String, Boolean> hackable = new HashMap<>();
        int count = 0;
        while (sc.hasNextLine() && count != numNodes) {
            String line = sc.nextLine().trim();
            if (line.isEmpty() || line.startsWith("#"))
                continue;
            String[] words = line.split("\\s+");
            hackable.put(words[0], Boolean.parseBoolean(words[1]));
            count++;
        }

        // build the graph - each entry is {neighbor, latency, encryption}
        HashMap<String, ArrayList<String[]>> graph = new HashMap<>();
        for (String node : hackable.keySet()) {
            graph.put(node, new ArrayList<>());
        }

        // read all the edges
        while (sc.hasNextLine()) {
            String line = sc.nextLine().trim();
            if (line.isEmpty() || line.startsWith("#"))
                continue;
            String[] words = line.split("\\s+");
            if (words.length < 4)
                continue;
            String u = words[0];
            String v = words[1];
            String lat = words[2];
            String enc = words[3];
            if (directed) {
                graph.get(u).add(new String[] { v, lat, enc });
            } else {
                graph.get(u).add(new String[] { v, lat, enc });
                graph.get(v).add(new String[] { u, lat, enc });
            }
        }
        sc.close();

        if (mode.equals("infect")) {
            runBFS(startNode, endNode, hackable, graph);
        } else if (mode.equals("patch")) {
            runDijkstra(serverNode, hackable, graph);
        } else {
            System.err.println("Error: unknown mode " + mode);
            System.exit(1);
        }
    }

    // task 1 - bfs but only through vulnerable nodes
    static void runBFS(String startNode, String endNode, HashMap<String, Boolean> hackable, HashMap<String, ArrayList<String[]>> graph) {

        if (startNode == null || endNode == null) {
            System.err.println("Error: need --src and --dst");
            System.exit(1);
        }
        if (!hackable.containsKey(startNode) || !hackable.containsKey(endNode)) {
            System.err.println("Error: unknown node");
            System.exit(1);
        }

        // if either endpoint isnt vulnerable just return -1
        if (!hackable.get(startNode) || !hackable.get(endNode)) {
            System.out.println(-1);
            return;
        }

        if (startNode.equals(endNode)) {
            System.out.println(0);
            return;
        }

        // jumpCount tracks how many hops to reach each node
        HashMap<String, Integer> jumpCount = new HashMap<>();
        Queue<String> toVisit = new LinkedList<>();
        jumpCount.put(startNode, 0);
        toVisit.add(startNode);

        while (!toVisit.isEmpty()) {
            String current = toVisit.poll();
            int stepsSoFar = jumpCount.get(current);

            for (String[] edge : graph.get(current)) { //relax
                String neighbor = edge[0];
                // skip non-vulnerable neighbors
                if (hackable.get(neighbor) && jumpCount.get(neighbor) == null) {
                    jumpCount.put(neighbor, stepsSoFar + 1);
                    toVisit.add(neighbor);
                }
            }
        }

        // check if we made it to endNode
        if (jumpCount.containsKey(endNode)) {
            System.out.println(jumpCount.get(endNode));
        } else {
            System.out.println(-1);
        }
    }

    // task 2 - dijkstra from patch server to all vulnerable nodes
    static void runDijkstra(String serverNode, HashMap<String, Boolean> hackable, HashMap<String, ArrayList<String[]>> graph) {

        if (serverNode == null) {
            System.err.println("Error: need --server");
            System.exit(1);
        }
        if (!hackable.containsKey(serverNode)) {
            System.err.println("Error: server node doesnt exist");
            System.exit(1);
        }
        if (hackable.get(serverNode)) {
            System.err.println("Error: server cant be vulnerable");
            System.exit(1);
        }

        // distances starts everything at infinity
        HashMap<String, Double> distances = new HashMap<>();
        for (String node : hackable.keySet()) {
            distances.put(node, Double.MAX_VALUE);
        }
        distances.put(serverNode, 0.0);

        // priority queue that picks the cheapest node next
        Comparator<String> byDist = new Comparator<String>() {
            public int compare(String a, String b) {
                return Double.compare(distances.get(a), distances.get(b));
            }
        };

        PriorityQueue<String> pq = new PriorityQueue<>(byDist);
        pq.add(serverNode);

        HashSet<String> seen = new HashSet<>();

        while (!pq.isEmpty()) {
            String current = pq.poll();

            if (seen.contains(current))
                continue;
            seen.add(current);

            double myCost = distances.get(current);

            for (String[] edge : graph.get(current)) {
                String neighbor = edge[0];
                double latency = Double.parseDouble(edge[1]);
                int enc = Integer.parseInt(edge[2]);

                // effective cost formula from the spec
                double realCost = latency * (1.0 + (3 - enc) / 10.0);
                double newCost = myCost + realCost;

                if (newCost < distances.get(neighbor)) {
                    distances.put(neighbor, newCost);
                    pq.add(neighbor);
                }
            }
        }

        // first check if any vulnerable node is totally unreachable
        for (String node : hackable.keySet()) {
            if (hackable.get(node) && distances.get(node) == Double.MAX_VALUE) {
                System.out.println("INF");
                return;
            }
        }

        // then grab the biggest distance among vulnerable nodes
        double biggestDist = 0.0;
        for (String node : hackable.keySet()) {
            if (hackable.get(node)) {
                if (distances.get(node) > biggestDist)
                    biggestDist = distances.get(node);
            }
        }

        System.out.printf("%.1f%n", biggestDist);
    }
}
