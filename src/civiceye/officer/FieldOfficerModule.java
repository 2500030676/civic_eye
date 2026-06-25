package civiceye.officer;

import civiceye.model.Incident;
import civiceye.util.*;

import java.util.*;

/**
 * MODULE 3 — Field Response Officer
 * Sectors: Traffic · Emergency Alerts · Healthcare · Infrastructure
 * DSA: Heap Sort / Max-Heap, Dijkstra, Bellman-Ford, BFS, Topological Sort, Merge Sort
 * CO Mapping: CO3, CO4, CO5
 */
public class FieldOfficerModule {

    private final IncidentMaxHeap taskQueue = new IncidentMaxHeap(50);
    private CityGraph cityGraph;
    private int incidentIdCounter = 2001;
    private final IncidentDAO incidentDAO = new IncidentDAO(); // DB

    public FieldOfficerModule() {
        buildCityGraph();
    }

    private void buildCityGraph() {
        cityGraph = new CityGraph(8);
        String[] zones = {"Depot", "Zone-A", "Zone-B", "Zone-C", "Zone-D", "Hospital", "FireStation", "PoliceHQ"};
        for (int i = 0; i < zones.length; i++) cityGraph.setName(i, zones[i]);

        cityGraph.addUndirectedEdge(0, 1, 5);
        cityGraph.addUndirectedEdge(0, 2, 7);
        cityGraph.addUndirectedEdge(1, 3, 4);
        cityGraph.addUndirectedEdge(1, 4, 6);
        cityGraph.addUndirectedEdge(2, 3, 3);
        cityGraph.addUndirectedEdge(3, 5, 8);
        cityGraph.addUndirectedEdge(4, 6, 5);
        cityGraph.addUndirectedEdge(5, 7, 4);
        cityGraph.addUndirectedEdge(6, 7, 6);
        cityGraph.addUndirectedEdge(2, 7, 10);
    }

    public void run(Scanner scanner) {
        System.out.println("\n╔══════════════════════════════════════════════════╗");
        System.out.println("║       MODULE 3 — FIELD RESPONSE OFFICER         ║");
        System.out.println("║  Sectors: Traffic, Emergency, Healthcare, Infra ║");
        System.out.println("║  CO3, CO4, CO5                                  ║");
        System.out.println("╚══════════════════════════════════════════════════╝");

        boolean running = true;
        while (running) {
            printMenu();
            System.out.print("Enter choice: ");
            String input = scanner.nextLine().trim();
            switch (input) {
                case "1": addTaskToQueue(scanner);        break;
                case "2": getNextTask();                  break;
                case "3": viewTaskQueue();                break;
                case "4": dijkstraRoute(scanner);         break;
                case "5": bellmanFordRoute(scanner);      break;
                case "6": bfsNearestDepot(scanner);       break;
                case "7": topoSortSubTasks();             break;
                case "8": mergeSortDailyLog();            break;
                case "9": updateIncidentStatus(scanner);  break;
                case "0": running = false;                break;
                default:  System.out.println("  Invalid option.");
            }
        }
    }

    private void printMenu() {
        System.out.println("\n┌─── FIELD OFFICER MENU ───────────────────────────┐");
        System.out.println("│  1. Add Incident to Queue  (Max-Heap — CO5)      │");
        System.out.println("│  2. Get Next Task          (HeapExtractMax — CO5)│");
        System.out.println("│  3. View Priority Queue    (Max-Heap — CO5)      │");
        System.out.println("│  4. Fastest Route          (Dijkstra — CO4)      │");
        System.out.println("│  5. Adaptive Re-Route      (Bellman-Ford — CO4)  │");
        System.out.println("│  6. Find Nearest Depot     (BFS — CO3)           │");
        System.out.println("│  7. Sub-Task Sequence      (Topo Sort — CO4)     │");
        System.out.println("│  8. Sort Daily Log         (Merge Sort — CO5)    │");
        System.out.println("│  9. Update Incident Status                       │");
        System.out.println("│  0. Back to Main Menu                            │");
        System.out.println("└──────────────────────────────────────────────────┘");
    }

    // 1. addTaskToQueue
    private void addTaskToQueue(Scanner scanner) {
        System.out.println("\n--- Add Incident to Priority Queue ---");
        String[] sectors = {"Traffic & Roads", "Emergency Alerts", "Healthcare", "Infrastructure"};
        for (int i = 0; i < sectors.length; i++)
            System.out.println("  " + (i + 1) + ". " + sectors[i]);
        System.out.print("Select sector (1-4): ");
        int sIdx = readInt(scanner, 1, 4) - 1;

        System.out.print("Description: ");
        String desc = scanner.nextLine().trim();

        System.out.print("Severity (1-5): ");
        int sev = readInt(scanner, 1, 5);

        System.out.print("Location: ");
        String loc = scanner.nextLine().trim();

        Incident incident = new Incident(incidentIdCounter++, sectors[sIdx], desc, sev, loc);
        taskQueue.insert(incident);

        // Save to DB
        try { incidentDAO.insert(incident); } catch (Exception e) { System.out.println("  [DB] Save failed: " + e.getMessage()); }

        System.out.println("  ✔ Incident added to priority queue: " + incident);
        System.out.println("  [Max-Heap] Queue size: " + taskQueue.size());
    }

    // 2. getNextTask
    private void getNextTask() {
        System.out.println("\n--- Get Next (Highest Priority) Task ---");
        Incident task = taskQueue.extractMax();
        if (task != null) {
            // Update status in DB
            try { incidentDAO.updateStatus(task.id, "EN_ROUTE"); } catch (Exception e) { System.out.println("  [DB] Update failed: " + e.getMessage()); }
            System.out.println("  [HeapExtractMax] Assigned task: " + task);
        } else {
            System.out.println("  No pending tasks in queue.");
        }
    }

    // 3. viewTaskQueue
    private void viewTaskQueue() {
        System.out.println("\n--- View Priority Queue ---");
        if (taskQueue.isEmpty()) {
            System.out.println("  Task queue is empty.");
            return;
        }
        taskQueue.printQueue();
    }

    // 4. dijkstraRoute
    private void dijkstraRoute(Scanner scanner) {
        System.out.println("\n--- Dijkstra Fastest Route (CO4) ---");
        printZoneMap();
        System.out.print("From zone (0-7): ");
        int src = readInt(scanner, 0, 7);
        System.out.print("To zone (0-7): ");
        int dest = readInt(scanner, 0, 7);
        cityGraph.dijkstraRoute(src, dest);
    }

    // 5. bellmanFordRoute
    private void bellmanFordRoute(Scanner scanner) {
        System.out.println("\n--- Bellman-Ford Adaptive Route (CO4) ---");
        printZoneMap();
        System.out.print("From zone (0-7): ");
        int src = readInt(scanner, 0, 7);
        System.out.print("To zone (0-7): ");
        int dest = readInt(scanner, 0, 7);
        cityGraph.bellmanFordAdaptive(src, dest);
    }

    // 6. bfsNearestDepot
    private void bfsNearestDepot(Scanner scanner) {
        System.out.println("\n--- BFS: Find Nearest Equipment Depot (CO3) ---");
        printZoneMap();
        System.out.print("Officer current zone (0-7): ");
        int src = readInt(scanner, 0, 7);
        Set<Integer> depots = new HashSet<>(Arrays.asList(0, 5, 6));
        cityGraph.bfsNearestUnit(src, depots);
    }

    // 7. topoSortSubTasks
    private void topoSortSubTasks() {
        System.out.println("\n--- Topological Sort: Sub-Task Sequencing (CO4) ---");
        CityGraph taskGraph = new CityGraph(6);
        taskGraph.setName(0, "Assess-Scene");
        taskGraph.setName(1, "Secure-Perimeter");
        taskGraph.setName(2, "Call-Backup");
        taskGraph.setName(3, "First-Aid");
        taskGraph.setName(4, "File-Report");
        taskGraph.setName(5, "Close-Incident");

        taskGraph.addEdge(0, 1, 1);
        taskGraph.addEdge(0, 2, 1);
        taskGraph.addEdge(1, 3, 1);
        taskGraph.addEdge(2, 3, 1);
        taskGraph.addEdge(3, 4, 1);
        taskGraph.addEdge(4, 5, 1);

        List<Integer> order = taskGraph.topologicalSort();
        System.out.println("  [Topological Sort] Sub-task execution order:");
        for (int i = 0; i < order.size(); i++) {
            System.out.println("    Step " + (i + 1) + ": " + taskGraph.getName(order.get(i)));
        }
    }

    // 8. mergeSortDailyLog
    private void mergeSortDailyLog() {
        System.out.println("\n--- Merge Sort Daily Task Log (CO5) ---");
        Incident[] log = {
            new Incident(2001, "Traffic & Roads",  "Signal malfunction",   3, "Zone-A"),
            new Incident(2002, "Emergency Alerts", "Gas leak",             5, "Zone-B"),
            new Incident(2003, "Healthcare",       "Ambulance request",    4, "Zone-C"),
            new Incident(2004, "Infrastructure",   "Power line down",      4, "Zone-D"),
        };
        log[0].timestamp = 1620;
        log[1].timestamp = 800;
        log[2].timestamp = 2100;
        log[3].timestamp = 1200;

        System.out.println("  Before sort (by timestamp):");
        for (Incident i : log) System.out.println("    ts=" + i.timestamp + " | " + i);

        SortingUtils.mergeSortDailyLog(log);

        System.out.println("  After Merge Sort:");
        for (Incident i : log) System.out.println("    ts=" + i.timestamp + " | " + i);
    }

    // 9. updateIncidentStatus
    private void updateIncidentStatus(Scanner scanner) {
        System.out.println("\n--- Update Incident Status ---");
        System.out.print("Incident ID: ");
        int id = readInt(scanner, 1, Integer.MAX_VALUE);
        System.out.println("  New status: 1-EN_ROUTE  2-ON_SITE  3-RESOLVED");
        String[] statuses = {"EN_ROUTE", "ON_SITE", "RESOLVED"};
        int choice = readInt(scanner, 1, 3);

        // Update in DB
        try { incidentDAO.updateStatus(id, statuses[choice - 1]); } catch (Exception e) { System.out.println("  [DB] Update failed: " + e.getMessage()); }

        System.out.println("  ✔ Incident " + id + " status → " + statuses[choice - 1]);
    }

    private void printZoneMap() {
        System.out.println("  City Zone Map:");
        System.out.println("  0=Depot  1=Zone-A  2=Zone-B  3=Zone-C  4=Zone-D");
        System.out.println("  5=Hospital  6=FireStation  7=PoliceHQ");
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
