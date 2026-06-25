package civiceye.dispatcher;

import civiceye.model.Deployment;
import civiceye.model.Incident;
import civiceye.util.*;

import java.util.*;

/**
 * MODULE 5 — Emergency Dispatcher
 * Sectors: Emergency Alerts · Healthcare · Surveillance · Traffic
 * DSA: Graph(Adj List), BFS, DFS, Kruskal/Prim MST, Dijkstra, Bellman-Ford,
 *      Floyd-Warshall, Activity Selection, Fractional Knapsack, Heap Sort
 * CO Mapping: CO3, CO4, CO5, CO6 — Most algorithmically intensive module
 */
public class EmergencyDispatcherModule {

    private CityGraph emergencyGraph;
    private final List<Deployment> deployments = new ArrayList<>();
    private final IncidentMaxHeap dispatchQueue = new IncidentMaxHeap(100);
    private int emergencyIdCounter = 5001;

    private final IncidentDAO   incidentDAO   = new IncidentDAO();   // DB
    private final DeploymentDAO deploymentDAO = new DeploymentDAO(); // DB

    public EmergencyDispatcherModule() {
        buildEmergencyGraph();
        loadSampleDeployments();
    }

    private void buildEmergencyGraph() {
        emergencyGraph = new CityGraph(10);
        String[] nodes = {
            "Control-Center", "FireStation-1", "FireStation-2",
            "Hospital-A", "Hospital-B", "Police-HQ",
            "EmgZone-1", "EmgZone-2", "EmgZone-3", "EmgZone-4"
        };
        for (int i = 0; i < nodes.length; i++)
            emergencyGraph.addEmergencyNode(i, nodes[i]);

        emergencyGraph.addRoute(0, 1, 5);
        emergencyGraph.addRoute(0, 2, 8);
        emergencyGraph.addRoute(0, 5, 3);
        emergencyGraph.addRoute(1, 6, 4);
        emergencyGraph.addRoute(1, 7, 6);
        emergencyGraph.addRoute(2, 8, 5);
        emergencyGraph.addRoute(2, 9, 7);
        emergencyGraph.addRoute(3, 6, 8);
        emergencyGraph.addRoute(3, 7, 5);
        emergencyGraph.addRoute(4, 8, 6);
        emergencyGraph.addRoute(4, 9, 4);
        emergencyGraph.addRoute(5, 6, 9);
        emergencyGraph.addRoute(5, 7, 7);
        emergencyGraph.addRoute(6, 7, 3);
        emergencyGraph.addRoute(8, 9, 2);
    }

    private void loadSampleDeployments() {
        deployments.add(new Deployment("Team-Alpha",  0,  5, "Emergency Alerts"));
        deployments.add(new Deployment("Team-Beta",   3,  8, "Healthcare"));
        deployments.add(new Deployment("Team-Gamma",  5, 10, "Traffic & Roads"));
        deployments.add(new Deployment("Team-Delta",  8, 15, "Surveillance"));
        deployments.add(new Deployment("Team-Echo",   9, 14, "Emergency Alerts"));
        deployments.add(new Deployment("Team-Foxtrot",11, 18, "Healthcare"));
        deployments.add(new Deployment("Team-Golf",   6, 12, "Traffic & Roads"));
    }

    public void run(Scanner scanner) {
        System.out.println("\n╔══════════════════════════════════════════════════╗");
        System.out.println("║       MODULE 5 — EMERGENCY DISPATCHER           ║");
        System.out.println("║  Sectors: Emergency, Healthcare, Surveillance,   ║");
        System.out.println("║           Traffic                                ║");
        System.out.println("║  CO3, CO4, CO5, CO6  (Most Intensive Module)    ║");
        System.out.println("╚══════════════════════════════════════════════════╝");

        boolean running = true;
        while (running) {
            printMenu();
            System.out.print("Enter choice: ");
            String input = scanner.nextLine().trim();
            switch (input) {
                case "1":  addEmergency(scanner);          break;
                case "2":  dispatchHighestPriority();      break;
                case "3":  bfsNearestUnit(scanner);        break;
                case "4":  dfsCheckCoverage(scanner);      break;
                case "5":  kruskalMST();                   break;
                case "6":  dijkstraDispatch(scanner);      break;
                case "7":  bellmanFordAdaptive(scanner);   break;
                case "8":  floydWarshallAllRoutes();       break;
                case "9":  activitySelection();            break;
                case "10": fractionalKnapsack();           break;
                case "11": heapSortEmergencies();          break;
                case "12": addCustomDeployment(scanner);   break;
                case "0":  running = false;                break;
                default:   System.out.println("  Invalid option.");
            }
        }
    }

    private void printMenu() {
        System.out.println("\n┌─── EMERGENCY DISPATCHER MENU ────────────────────┐");
        System.out.println("│  1.  Register Emergency       (Max-Heap — CO5)  │");
        System.out.println("│  2.  Dispatch Highest Priority(HeapMax — CO5)   │");
        System.out.println("│  3.  Find Nearest Unit        (BFS — CO3)       │");
        System.out.println("│  4.  Zone Coverage Check      (DFS — CO3)       │");
        System.out.println("│  5.  Emergency Network MST    (Kruskal — CO3)   │");
        System.out.println("│  6.  Fastest Dispatch Route   (Dijkstra — CO4)  │");
        System.out.println("│  7.  Adaptive Re-Route        (Bellman — CO4)   │");
        System.out.println("│  8.  All-Pairs Distances      (Floyd — CO4)     │");
        System.out.println("│  9.  Schedule Team Deployments(Activity — CO6)  │");
        System.out.println("│  10. Allocate Supplies        (Frac.Knapsack—CO6│");
        System.out.println("│  11. Prioritize Queue         (Heap Sort — CO5) │");
        System.out.println("│  12. Add Custom Deployment                      │");
        System.out.println("│  0.  Back to Main Menu                          │");
        System.out.println("└──────────────────────────────────────────────────┘");
    }

    // 1. addEmergency
    private void addEmergency(Scanner scanner) {
        System.out.println("\n--- Register Emergency ---");
        String[] sectors = {"Emergency Alerts", "Healthcare", "Surveillance", "Traffic & Roads"};
        for (int i = 0; i < sectors.length; i++)
            System.out.println("  " + (i + 1) + ". " + sectors[i]);
        System.out.print("Sector (1-4): ");
        int sIdx = readInt(scanner, 1, 4) - 1;

        System.out.print("Description: ");
        String desc = scanner.nextLine().trim();

        System.out.print("Severity (1-5): ");
        int sev = readInt(scanner, 1, 5);

        System.out.print("Location: ");
        String loc = scanner.nextLine().trim();

        Incident e = new Incident(emergencyIdCounter++, sectors[sIdx], desc, sev, loc);
        dispatchQueue.insert(e);

        // Save to DB
        try { incidentDAO.insert(e); } catch (Exception ex) { System.out.println("  [DB] Save failed: " + ex.getMessage()); }

        System.out.println("  ✔ Emergency registered: " + e);
    }

    // 2. dispatchHighestPriority
    private void dispatchHighestPriority() {
        System.out.println("\n--- Dispatch Highest Priority Emergency ---");
        Incident e = dispatchQueue.extractMax();
        if (e != null) {
            e.status = "DISPATCHED";
            // Update in DB
            try { incidentDAO.updateStatus(e.id, "DISPATCHED"); } catch (Exception ex) { System.out.println("  [DB] Update failed: " + ex.getMessage()); }
            System.out.println("  [DISPATCH] Highest-severity emergency: " + e);
            System.out.println("  ✔ Dispatched! Status: DISPATCHED");
        } else {
            System.out.println("  No emergencies in queue.");
        }
    }

    // 3. bfsNearestUnit
    private void bfsNearestUnit(Scanner scanner) {
        System.out.println("\n--- BFS: Find Nearest Emergency Unit (CO3) ---");
        printNodeMap();
        System.out.print("Emergency site node (0-9): ");
        int src = readInt(scanner, 0, 9);
        Set<Integer> units = new HashSet<>(Arrays.asList(1, 2, 3, 4, 5));
        emergencyGraph.bfsNearestUnit(src, units);
    }

    // 4. dfsCheckCoverage
    private void dfsCheckCoverage(Scanner scanner) {
        System.out.println("\n--- DFS: Zone Coverage Check (CO3) ---");
        printNodeMap();
        System.out.print("Dispatch zone node (0-9): ");
        int src = readInt(scanner, 0, 9);
        emergencyGraph.dfsCheckCoverage(src);
    }

    // 5. kruskalMST
    private void kruskalMST() {
        System.out.println("\n--- Kruskal MST: Emergency Communication Network (CO3) ---");
        emergencyGraph.kruskalEmergencyMST();
    }

    // 6. dijkstraDispatch
    private void dijkstraDispatch(Scanner scanner) {
        System.out.println("\n--- Dijkstra: Fastest Dispatch Route (CO4) ---");
        printNodeMap();
        System.out.print("Unit position (0-9): ");
        int src = readInt(scanner, 0, 9);
        System.out.print("Emergency target (0-9): ");
        int dest = readInt(scanner, 0, 9);
        emergencyGraph.dijkstraRoute(src, dest);
    }

    // 7. bellmanFordAdaptive
    private void bellmanFordAdaptive(Scanner scanner) {
        System.out.println("\n--- Bellman-Ford: Adaptive Dispatch Route (CO4) ---");
        printNodeMap();
        System.out.print("Source node (0-9): ");
        int src = readInt(scanner, 0, 9);
        System.out.print("Target node (0-9): ");
        int dest = readInt(scanner, 0, 9);
        emergencyGraph.bellmanFordAdaptive(src, dest);
    }

    // 8. floydWarshallAllRoutes
    private void floydWarshallAllRoutes() {
        System.out.println("\n--- Floyd-Warshall: All-Pairs Shortest Paths (CO4) ---");
        emergencyGraph.printFloydWarshall();
    }

    // 9. activitySelection
    private void activitySelection() {
        System.out.println("\n--- Activity Selection: Schedule Team Deployments (CO6) ---");
        System.out.println("  Current deployments:");
        for (Deployment d : deployments)
            System.out.println("    " + d);
        GreedyDP.activitySelection(deployments);
    }

    // 10. fractionalKnapsack
    private void fractionalKnapsack() {
        System.out.println("\n--- Fractional Knapsack: Emergency Supply Allocation (CO6) ---");
        List<GreedyDP.Supply> supplies = new ArrayList<>();
        supplies.add(new GreedyDP.Supply("Medical Kits",      30, 90));
        supplies.add(new GreedyDP.Supply("Fire Extinguishers",20, 50));
        supplies.add(new GreedyDP.Supply("Water Tankers",     50, 120));
        supplies.add(new GreedyDP.Supply("Rescue Ropes",      10, 40));
        supplies.add(new GreedyDP.Supply("First Aid Boxes",   15, 45));

        System.out.println("  Available supplies:");
        for (GreedyDP.Supply s : supplies)
            System.out.printf("    %s (wt=%.0f, val=%.0f, ratio=%.2f)%n",
                    s.name, s.weight, s.value, s.value / s.weight);

        GreedyDP.fractionalKnapsack(new ArrayList<>(supplies), 60);
    }

    // 11. heapSortEmergencies
    private void heapSortEmergencies() {
        System.out.println("\n--- Heap Sort: Prioritize Emergency Queue (CO5) ---");
        Incident[] queue = {
            new Incident(5001, "Emergency Alerts", "Gas leak — 500m radius", 5, "Zone-7"),
            new Incident(5002, "Healthcare",        "Multi-vehicle accident",  4, "Zone-3"),
            new Incident(5003, "Surveillance",      "Crowd stampede alert",    4, "Zone-5"),
            new Incident(5004, "Traffic & Roads",   "Massive traffic jam",     2, "Zone-2"),
            new Incident(5005, "Emergency Alerts",  "Building fire",           5, "Zone-9"),
        };
        SortingUtils.heapSortEmergencies(queue);
        System.out.println("  Dispatch order:");
        for (int i = 0; i < queue.length; i++)
            System.out.println("    " + (i + 1) + ". " + queue[i]);
    }

    // 12. addCustomDeployment
    private void addCustomDeployment(Scanner scanner) {
        System.out.println("\n--- Add Team Deployment ---");
        System.out.print("Team ID: ");
        String teamId = scanner.nextLine().trim();
        System.out.print("Sector: ");
        String sector = scanner.nextLine().trim();
        System.out.print("Start time: ");
        int start = readInt(scanner, 0, 100);
        System.out.print("End time: ");
        int end = readInt(scanner, start + 1, 200);

        Deployment d = new Deployment(teamId, start, end, sector);
        deployments.add(d);

        // Save to DB
        try { deploymentDAO.insert(d); } catch (Exception e) { System.out.println("  [DB] Save failed: " + e.getMessage()); }

        System.out.println("  ✔ Deployment added: " + teamId);
    }

    private void printNodeMap() {
        System.out.println("  Emergency Network:");
        System.out.println("  0=Control-Center  1=FireStation-1  2=FireStation-2");
        System.out.println("  3=Hospital-A  4=Hospital-B  5=Police-HQ");
        System.out.println("  6=EmgZone-1  7=EmgZone-2  8=EmgZone-3  9=EmgZone-4");
    }

    private int readInt(Scanner scanner, int min, int max) {
        while (true) {
            try {
                int val = Integer.parseInt(scanner.nextLine().trim());
                if (val >= min && val <= max) return val;
                System.out.print("  Enter between " + min + " and " + max + ": ");
            } catch (NumberFormatException e) {
                System.out.print("  Invalid. Enter a number: ");
            }
        }
    }
}
