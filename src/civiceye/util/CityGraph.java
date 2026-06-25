package civiceye.util;

import java.util.*;

/**
 * Weighted Directed Graph (Adjacency List) — CO3, CO4
 * Models city road network and emergency zone connectivity.
 */
public class CityGraph {

    public static class Edge {
        public int to, weight;
        public Edge(int to, int weight) { this.to = to; this.weight = weight; }
    }

    private final int V;
    private final List<List<Edge>> adj;
    private final Map<Integer, String> nodeNames; // zone/node labels

    public static final int INF = Integer.MAX_VALUE / 2;

    public CityGraph(int V) {
        this.V = V;
        adj = new ArrayList<>();
        nodeNames = new HashMap<>();
        for (int i = 0; i < V; i++) adj.add(new ArrayList<>());
    }

    public void addEdge(int u, int v, int weight) {
        adj.get(u).add(new Edge(v, weight));
    }

    public void addUndirectedEdge(int u, int v, int weight) {
        addEdge(u, v, weight);
        addEdge(v, u, weight);
    }

    public void setName(int node, String name) { nodeNames.put(node, name); }

    public String getName(int node) { return nodeNames.getOrDefault(node, "Zone-" + node); }

    // ---------------------------------------------------------------
    // BFS — CO3: Find nearest available unit / equipment depot
    // ---------------------------------------------------------------
    public int[] bfs(int src) {
        int[] dist = new int[V];
        Arrays.fill(dist, -1);
        Queue<Integer> q = new LinkedList<>();
        dist[src] = 0;
        q.offer(src);
        while (!q.isEmpty()) {
            int u = q.poll();
            for (Edge e : adj.get(u)) {
                if (dist[e.to] == -1) {
                    dist[e.to] = dist[u] + 1;
                    q.offer(e.to);
                }
            }
        }
        return dist;
    }

    public int bfsNearestUnit(int src, Set<Integer> availableUnits) {
        System.out.println("  [BFS] Finding nearest unit from " + getName(src) + "...");
        int[] dist = bfs(src);
        int nearest = -1, minDist = INF;
        for (int unit : availableUnits) {
            if (dist[unit] != -1 && dist[unit] < minDist) {
                minDist = dist[unit];
                nearest = unit;
            }
        }
        if (nearest != -1)
            System.out.println("  [BFS] Nearest unit: " + getName(nearest) + " (hops: " + minDist + ")");
        else
            System.out.println("  [BFS] No reachable unit found.");
        return nearest;
    }

    // ---------------------------------------------------------------
    // DFS — CO3: Zone connectivity check
    // ---------------------------------------------------------------
    public boolean[] dfsConnectivity(int src) {
        boolean[] visited = new boolean[V];
        dfs(src, visited);
        return visited;
    }

    private void dfs(int u, boolean[] visited) {
        visited[u] = true;
        for (Edge e : adj.get(u)) {
            if (!visited[e.to]) dfs(e.to, visited);
        }
    }

    public void dfsCheckCoverage(int src) {
        System.out.println("  [DFS] Checking zone coverage from " + getName(src) + "...");
        boolean[] visited = dfsConnectivity(src);
        int covered = 0;
        for (int i = 0; i < V; i++) {
            if (visited[i]) { System.out.println("    ✔ " + getName(i)); covered++; }
            else             { System.out.println("    ✘ " + getName(i) + " [ISOLATED]"); }
        }
        System.out.println("  [DFS] Coverage: " + covered + "/" + V + " zones reachable.");
    }

    // ---------------------------------------------------------------
    // Topological Sort — CO4 (for Field Officer sub-tasks)
    // ---------------------------------------------------------------
    public List<Integer> topologicalSort() {
        boolean[] visited = new boolean[V];
        Stack<Integer> stack = new Stack<>();
        for (int i = 0; i < V; i++)
            if (!visited[i]) topoHelper(i, visited, stack);
        List<Integer> order = new ArrayList<>();
        while (!stack.isEmpty()) order.add(stack.pop());
        return order;
    }

    private void topoHelper(int u, boolean[] visited, Stack<Integer> stack) {
        visited[u] = true;
        for (Edge e : adj.get(u))
            if (!visited[e.to]) topoHelper(e.to, visited, stack);
        stack.push(u);
    }

    // ---------------------------------------------------------------
    // Dijkstra's Algorithm — CO4
    // ---------------------------------------------------------------
    public int[] dijkstra(int src) {
        int[] dist = new int[V];
        Arrays.fill(dist, INF);
        dist[src] = 0;
        PriorityQueue<int[]> pq = new PriorityQueue<>(Comparator.comparingInt(a -> a[1]));
        pq.offer(new int[]{src, 0});
        while (!pq.isEmpty()) {
            int[] curr = pq.poll();
            int u = curr[0], d = curr[1];
            if (d > dist[u]) continue;
            for (Edge e : adj.get(u)) {
                if (dist[u] + e.weight < dist[e.to]) {
                    dist[e.to] = dist[u] + e.weight;
                    pq.offer(new int[]{e.to, dist[e.to]});
                }
            }
        }
        return dist;
    }

    public void dijkstraRoute(int src, int dest) {
        int[] dist = dijkstra(src);
        int[] prev = dijkstraPrev(src);
        System.out.println("  [Dijkstra] Fastest route: " + getName(src) + " → " + getName(dest));
        if (dist[dest] == INF) {
            System.out.println("  [Dijkstra] No path found!");
            return;
        }
        // Reconstruct path
        List<Integer> path = new ArrayList<>();
        for (int at = dest; at != -1; at = prev[at]) path.add(0, at);
        System.out.print("    Path: ");
        for (int i = 0; i < path.size(); i++) {
            System.out.print(getName(path.get(i)));
            if (i < path.size() - 1) System.out.print(" → ");
        }
        System.out.println("\n    Total distance: " + dist[dest]);
    }

    private int[] dijkstraPrev(int src) {
        int[] dist = new int[V], prev = new int[V];
        Arrays.fill(dist, INF);
        Arrays.fill(prev, -1);
        dist[src] = 0;
        PriorityQueue<int[]> pq = new PriorityQueue<>(Comparator.comparingInt(a -> a[1]));
        pq.offer(new int[]{src, 0});
        while (!pq.isEmpty()) {
            int[] curr = pq.poll();
            int u = curr[0], d = curr[1];
            if (d > dist[u]) continue;
            for (Edge e : adj.get(u)) {
                if (dist[u] + e.weight < dist[e.to]) {
                    dist[e.to] = dist[u] + e.weight;
                    prev[e.to] = u;
                    pq.offer(new int[]{e.to, dist[e.to]});
                }
            }
        }
        return prev;
    }

    // ---------------------------------------------------------------
    // Bellman-Ford — CO4: Adaptive routing with dynamic weights
    // ---------------------------------------------------------------
    public int[] bellmanFord(int src) {
        int[] dist = new int[V];
        Arrays.fill(dist, INF);
        dist[src] = 0;
        for (int i = 0; i < V - 1; i++) {
            for (int u = 0; u < V; u++) {
                if (dist[u] == INF) continue;
                for (Edge e : adj.get(u)) {
                    if (dist[u] + e.weight < dist[e.to])
                        dist[e.to] = dist[u] + e.weight;
                }
            }
        }
        return dist;
    }

    public void bellmanFordAdaptive(int src, int dest) {
        System.out.println("  [Bellman-Ford] Adaptive route from " + getName(src) + " → " + getName(dest));
        int[] dist = bellmanFord(src);
        if (dist[dest] == INF)
            System.out.println("  [Bellman-Ford] No path (negative cycle or unreachable).");
        else
            System.out.println("    Adaptive distance: " + dist[dest]);
    }

    // ---------------------------------------------------------------
    // Floyd-Warshall — CO4: All-pairs shortest paths
    // ---------------------------------------------------------------
    public int[][] floydWarshall() {
        int[][] dist = new int[V][V];
        for (int[] row : dist) Arrays.fill(row, INF);
        for (int i = 0; i < V; i++) dist[i][i] = 0;
        for (int u = 0; u < V; u++)
            for (Edge e : adj.get(u))
                dist[u][e.to] = Math.min(dist[u][e.to], e.weight);
        for (int k = 0; k < V; k++)
            for (int i = 0; i < V; i++)
                for (int j = 0; j < V; j++)
                    if (dist[i][k] != INF && dist[k][j] != INF)
                        dist[i][j] = Math.min(dist[i][j], dist[i][k] + dist[k][j]);
        return dist;
    }

    public void printFloydWarshall() {
        System.out.println("  [Floyd-Warshall] All-pairs shortest paths:");
        int[][] dist = floydWarshall();
        System.out.printf("  %-15s", "FROM \\ TO");
        for (int j = 0; j < V; j++) System.out.printf("%-12s", getName(j));
        System.out.println();
        for (int i = 0; i < V; i++) {
            System.out.printf("  %-15s", getName(i));
            for (int j = 0; j < V; j++) {
                if (dist[i][j] == INF) System.out.printf("%-12s", "∞");
                else                   System.out.printf("%-12d", dist[i][j]);
            }
            System.out.println();
        }
    }

    // ---------------------------------------------------------------
    // Kruskal's MST — CO3: Min-cost emergency communication network
    // ---------------------------------------------------------------
    public void kruskalMST() {
        System.out.println("  [Kruskal MST] Building minimum-cost emergency communication network...");
        // Collect all edges
        List<int[]> edges = new ArrayList<>(); // {u, v, w}
        for (int u = 0; u < V; u++)
            for (Edge e : adj.get(u))
                edges.add(new int[]{u, e.to, e.weight});
        edges.sort(Comparator.comparingInt(a -> a[2]));
        int[] parent = new int[V], rank = new int[V];
        for (int i = 0; i < V; i++) parent[i] = i;
        int totalCost = 0;
        for (int[] edge : edges) {
            int pu = find(parent, edge[0]), pv = find(parent, edge[1]);
            if (pu != pv) {
                union(parent, rank, pu, pv);
                System.out.printf("    Link: %s ↔ %s (cost: %d)%n",
                        getName(edge[0]), getName(edge[1]), edge[2]);
                totalCost += edge[2];
            }
        }
        System.out.println("    Total MST cost: " + totalCost);
    }

    private int find(int[] parent, int x) {
        if (parent[x] != x) parent[x] = find(parent, parent[x]);
        return parent[x];
    }

    private void union(int[] parent, int[] rank, int x, int y) {
        if (rank[x] < rank[y]) { int tmp = x; x = y; y = tmp; }
        parent[y] = x;
        if (rank[x] == rank[y]) rank[x]++;
    }

    /**
     * addEmergencyNode(zoneId, type) — as named in document key functions (Dispatcher)
     * Registers a zone node with a type label in the emergency graph.
     */
    public void addEmergencyNode(int zoneId, String type) {
        setName(zoneId, type);
    }

    /**
     * addRoute(u, v, distance) — as named in document key functions (Dispatcher)
     * Adds a weighted road edge between two emergency zones.
     */
    public void addRoute(int u, int v, int distance) {
        addUndirectedEdge(u, v, distance);
    }

    /**
     * kruskalEmergencyMST() — as named in document key functions (Dispatcher)
     * Alias for kruskalMST() — designs minimum-cost emergency communication network.
     */
    public void kruskalEmergencyMST() {
        kruskalMST();
    }

    public int getV() { return V; }
    public List<Edge> getAdj(int u) { return adj.get(u); }
}
