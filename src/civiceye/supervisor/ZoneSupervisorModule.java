package civiceye.supervisor;

import civiceye.util.*;

import java.util.List;
import java.util.Scanner;

/**
 * MODULE 4 — Zone Supervisor
 * Sectors: All Sectors — Zone-Level Analytics & Oversight
 * DSA: Segment Tree, Fenwick Tree (BIT), B+ Tree, LIS (DP), DFS, Counting Sort
 * CO Mapping: CO2, CO3, CO5, CO6
 */
public class ZoneSupervisorModule {

    private static final int NUM_ZONES = 10;
    private static final String[] ZONE_NAMES = {
        "North", "South", "East", "West", "Central",
        "NE", "NW", "SE", "SW", "Downtown"
    };

    private final SegmentTree  segTree = new SegmentTree(NUM_ZONES);
    private final FenwickTree  fenwick = new FenwickTree(NUM_ZONES);
    private final BPlusTree    bpTree  = new BPlusTree();
    private final CityGraph    zoneGraph;
    private final int[] zoneIncidents = new int[NUM_ZONES];

    private final IncidentDAO incidentDAO = new IncidentDAO(); // DB

    public ZoneSupervisorModule() {
        zoneGraph = new CityGraph(NUM_ZONES);
        for (int i = 0; i < NUM_ZONES; i++) zoneGraph.setName(i, ZONE_NAMES[i]);
        zoneGraph.addUndirectedEdge(0, 4, 1);
        zoneGraph.addUndirectedEdge(1, 4, 1);
        zoneGraph.addUndirectedEdge(2, 4, 1);
        zoneGraph.addUndirectedEdge(3, 4, 1);
        zoneGraph.addUndirectedEdge(0, 5, 1);
        zoneGraph.addUndirectedEdge(0, 6, 1);
        zoneGraph.addUndirectedEdge(1, 7, 1);
        zoneGraph.addUndirectedEdge(1, 8, 1);
        zoneGraph.addUndirectedEdge(4, 9, 1);
    }

    public void run(Scanner scanner) {
        System.out.println("\n╔══════════════════════════════════════════════════╗");
        System.out.println("║         MODULE 4 — ZONE SUPERVISOR              ║");
        System.out.println("║  Sectors: All | CO2, CO3, CO5, CO6              ║");
        System.out.println("╚══════════════════════════════════════════════════╝");

        boolean running = true;
        while (running) {
            printMenu();
            System.out.print("Enter choice: ");
            String input = scanner.nextLine().trim();
            switch (input) {
                case "1": logIncident(scanner);           break;
                case "2": segTreeRangeQuery(scanner);     break;
                case "3": fenwickPrefixQuery(scanner);    break;
                case "4": lisIncidentTrend();             break;
                case "5": dfsZoneConnectivity(scanner);   break;
                case "6": countingSortZonesByVolume();    break;
                case "7": generateZoneReport(scanner);    break;
                case "8": bplusDateRangeQuery(scanner);   break;
                case "0": running = false;                break;
                default:  System.out.println("  Invalid option.");
            }
        }
    }

    private void printMenu() {
        System.out.println("\n┌─── ZONE SUPERVISOR MENU ─────────────────────────┐");
        System.out.println("│  1. Log Incident in Zone     (SegTree+Fenwick)   │");
        System.out.println("│  2. Range Incident Query     (Segment Tree — CO2)│");
        System.out.println("│  3. Cumulative Query         (Fenwick Tree — CO2)│");
        System.out.println("│  4. Detect Rising Trend      (LIS — CO6)         │");
        System.out.println("│  5. Zone Connectivity Check  (DFS — CO3)         │");
        System.out.println("│  6. Rank Zones by Volume     (Counting Sort—CO5) │");
        System.out.println("│  7. Generate Zone Report                         │");
        System.out.println("│  8. Date Range Sector Query  (B+ Tree — CO2)     │");
        System.out.println("│  0. Back to Main Menu                            │");
        System.out.println("└──────────────────────────────────────────────────┘");
    }

    // 1. logIncident
    private void logIncident(Scanner scanner) {
        System.out.println("\n--- Log Incident in Zone ---");
        printZoneList();
        System.out.print("Zone index (0-" + (NUM_ZONES - 1) + "): ");
        int idx = readInt(scanner, 0, NUM_ZONES - 1);
        System.out.print("Number of incidents to log: ");
        int count = readInt(scanner, 1, 100);

        zoneIncidents[idx] += count;
        segTree.segTreeUpdate(idx, count);
        fenwick.fenwickPointUpdate(idx + 1, count);

        // Save each incident to DB
        for (int i = 0; i < count; i++) {
            civiceye.model.Incident inc = new civiceye.model.Incident(
                (int)(System.currentTimeMillis() % 100000) + i,
                ZONE_NAMES[idx], "Zone log entry", 1, ZONE_NAMES[idx]
            );
            try { incidentDAO.insert(inc); } catch (Exception e) { /* skip */ }
        }

        System.out.println("  ✔ Logged " + count + " incidents in " + ZONE_NAMES[idx]);
        System.out.println("  [segTreeUpdate] Updated zone index " + idx);
        System.out.println("  [fenwickPointUpdate] Updated prefix sum at index " + (idx + 1));
    }

    // 2. segTreeRangeQuery
    private void segTreeRangeQuery(Scanner scanner) {
        System.out.println("\n--- Segment Tree Range Query (CO2) ---");
        printZoneList();
        System.out.print("From zone index L (0-" + (NUM_ZONES - 1) + "): ");
        int l = readInt(scanner, 0, NUM_ZONES - 1);
        System.out.print("To zone index R (" + l + "-" + (NUM_ZONES - 1) + "): ");
        int r = readInt(scanner, l, NUM_ZONES - 1);

        int total = segTree.segTreeRangeQuery(l, r, "ALL");
        System.out.printf("  [segTreeRangeQuery] Total incidents in zones %s to %s: %d%n",
                ZONE_NAMES[l], ZONE_NAMES[r], total);
    }

    // 3. fenwickPrefixQuery
    private void fenwickPrefixQuery(Scanner scanner) {
        System.out.println("\n--- Fenwick Tree Prefix Query (CO2) ---");
        printZoneList();
        System.out.print("Cumulative up to zone index (0-" + (NUM_ZONES - 1) + "): ");
        int idx = readInt(scanner, 0, NUM_ZONES - 1);
        int cumulative = fenwick.fenwickPrefixQuery(idx + 1);
        System.out.printf("  [fenwickPrefixQuery] Cumulative incidents from %s to %s: %d%n",
                ZONE_NAMES[0], ZONE_NAMES[idx], cumulative);

        if (idx > 0) {
            System.out.print("  Range query — from zone index: ");
            int l = readInt(scanner, 0, idx);
            System.out.printf("  [Fenwick] Range [%s, %s]: %d%n",
                    ZONE_NAMES[l], ZONE_NAMES[idx], fenwick.rangeQuery(l + 1, idx + 1));
        }
    }

    // 4. lisIncidentTrend
    private void lisIncidentTrend() {
        System.out.println("\n--- LIS: Detect Rising Incident Trend (CO6) ---");
        int[] monthlyCounts = {12, 15, 10, 18, 22, 20, 25, 24, 30, 35, 32, 40};
        System.out.println("  Sample monthly counts (12 months):");
        GreedyDP.lisIncidentTrend(monthlyCounts);
    }

    // 5. dfsZoneConnectivity
    private void dfsZoneConnectivity(Scanner scanner) {
        System.out.println("\n--- DFS Zone Connectivity Check (CO3) ---");
        printZoneList();
        System.out.print("Starting zone index: ");
        int src = readInt(scanner, 0, NUM_ZONES - 1);
        zoneGraph.dfsCheckCoverage(src);
    }

    // 6. countingSortZonesByVolume
    private void countingSortZonesByVolume() {
        System.out.println("\n--- Counting Sort: Rank Zones by Volume (CO5) ---");
        SortingUtils.countingSortZonesByVolume(zoneIncidents, ZONE_NAMES);
    }

    // 7. generateZoneReport
    private void generateZoneReport(Scanner scanner) {
        System.out.println("\n--- Generate Zone Report ---");
        printZoneList();
        System.out.print("Select zone (0-" + (NUM_ZONES - 1) + "): ");
        int idx = readInt(scanner, 0, NUM_ZONES - 1);

        int total = segTree.rangeQuery(idx, idx);
        int cumulative = fenwick.prefixQuery(idx + 1);

        System.out.println("\n  ═══════════════════════════════════════════════");
        System.out.println("  ZONE REPORT: " + ZONE_NAMES[idx]);
        System.out.println("  ═══════════════════════════════════════════════");
        System.out.println("  Total Incidents in Zone: " + total);
        System.out.println("  Cumulative (Zone-0 to this zone): " + cumulative);

        System.out.println("\n  All Zone Summary:");
        int grand = 0;
        for (int i = 0; i < NUM_ZONES; i++) {
            System.out.printf("    %-12s : %d incidents%n", ZONE_NAMES[i], zoneIncidents[i]);
            grand += zoneIncidents[i];
        }
        System.out.println("  Grand Total: " + grand);
        System.out.println("  ═══════════════════════════════════════════════");
    }

    // 8. bplusDateRangeQuery
    private void bplusDateRangeQuery(Scanner scanner) {
        System.out.println("\n--- B+ Tree Date Range Query (CO2) ---");
        System.out.println("  (IDs represent date-indexed complaint records)");
        System.out.print("  From complaint ID: ");
        int from = readInt(scanner, 0, Integer.MAX_VALUE);
        System.out.print("  To complaint ID: ");
        int to = readInt(scanner, 0, Integer.MAX_VALUE);
        System.out.println("  Sectors: ALL / Traffic / Complaints / Emergency / Infrastructure / Healthcare / Surveillance");
        System.out.print("  Filter by sector (press Enter for ALL): ");
        String sector = scanner.nextLine().trim();

        List<civiceye.model.Complaint> results = bpTree.bplusDateRangeQuery(from, to, sector);
        System.out.println("  [bplusDateRangeQuery] Results for sector='" +
                (sector.isEmpty() ? "ALL" : sector) + "' in range [" + from + ", " + to + "]:");
        if (results.isEmpty())
            System.out.println("  No complaints found. Log incidents and use the B+ Tree range query after filing complaints.");
        else
            for (civiceye.model.Complaint c : results) System.out.println("    " + c);
    }

    private void printZoneList() {
        System.out.print("  Zones: ");
        for (int i = 0; i < NUM_ZONES; i++)
            System.out.print(i + "=" + ZONE_NAMES[i] + "  ");
        System.out.println();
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
