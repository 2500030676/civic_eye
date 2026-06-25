package civiceye.admin;

import civiceye.model.Complaint;
import civiceye.model.Incident;
import civiceye.model.RepairTask;
import civiceye.util.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;

/**
 * MODULE 1 — Admin
 * Sectors: All 6 — Platform-Wide Management
 * DSA: AVL Tree, BST, B-Tree, B+ Tree, Fenwick Tree, Merge Sort, Counting Sort, 0/1 Knapsack
 * CO Mapping: CO1, CO2, CO5, CO6
 */
public class AdminModule {

    private static final String[] SECTORS = {
        "Traffic & Roads", "Public Complaints", "Emergency Alerts",
        "Infrastructure", "Healthcare", "Surveillance"
    };

    // Data structures
    private final AVLTree    avlTree    = new AVLTree();
    private final BST        bst        = new BST();
    private final BTree      bTree      = new BTree();
    private final BPlusTree  bPlusTree  = new BPlusTree();
    private final FenwickTree fenwick   = new FenwickTree(100);
    private int incidentIdCounter = 1;
    private int complaintIdCounter = 1001;

    private final IncidentDAO  incidentDAO  = new IncidentDAO();  // DB
    private final ComplaintDAO complaintDAO = new ComplaintDAO(); // DB

    // -------------------------------------------------------------------------
    public void run(Scanner scanner) {
        System.out.println("\n╔══════════════════════════════════════════════════╗");
        System.out.println("║         MODULE 1 — ADMIN (Platform-Wide)        ║");
        System.out.println("║  Sectors: All 6 | CO1, CO2, CO5, CO6            ║");
        System.out.println("╚══════════════════════════════════════════════════╝");

        boolean running = true;
        while (running) {
            printMenu();
            System.out.print("Enter choice: ");
            String input = scanner.nextLine().trim();
            switch (input) {
                case "1":  addIncident(scanner);          break;
                case "2":  searchIncident(scanner);       break;
                case "3":  deleteIncident(scanner);       break;
                case "4":  viewAllIncidents();            break;
                case "5":  btreeBulkInsert();             break;
                case "6":  bplusRangeQuery(scanner);      break;
                case "7":  fenwickQuery(scanner);         break;
                case "8":  mergeSortReports();            break;
                case "9":  zeroOneKnapsackDemo(scanner);  break;
                case "10": generateSectorReport(scanner); break;
                case "0":  running = false;               break;
                default:   System.out.println("  Invalid option.");
            }
        }
    }

    private void printMenu() {
        System.out.println("\n┌─── ADMIN MENU ───────────────────────────────────┐");
        System.out.println("│  1.  Add Incident           (AVL Tree — CO1)     │");
        System.out.println("│  2.  Search Incident        (AVL/BST — CO1)      │");
        System.out.println("│  3.  Delete Incident        (AVL Tree — CO1)     │");
        System.out.println("│  4.  View All Incidents     (In-Order — CO1)     │");
        System.out.println("│  5.  Bulk Insert Complaints (B-Tree — CO2)       │");
        System.out.println("│  6.  Date Range Query       (B+ Tree — CO2)      │");
        System.out.println("│  7.  Zone Complaint Stats   (Fenwick Tree — CO2) │");
        System.out.println("│  8.  Sort Audit Reports     (Merge Sort — CO5)   │");
        System.out.println("│  9.  Budget Repair Planner  (0/1 Knapsack — CO6) │");
        System.out.println("│  10. Generate Sector Report                      │");
        System.out.println("│  0.  Back to Main Menu                           │");
        System.out.println("└──────────────────────────────────────────────────┘");
    }

    // 1. addIncident
    private void addIncident(Scanner scanner) {
        System.out.println("\n--- Add Incident ---");
        System.out.println("Sectors: ");
        for (int i = 0; i < SECTORS.length; i++)
            System.out.println("  " + (i + 1) + ". " + SECTORS[i]);
        System.out.print("Select sector (1-6): ");
        int sIdx = readInt(scanner, 1, 6) - 1;

        System.out.print("Description: ");
        String desc = scanner.nextLine().trim();

        System.out.print("Severity (1-5): ");
        int sev = readInt(scanner, 1, 5);

        System.out.print("Location: ");
        String loc = scanner.nextLine().trim();

        Incident incident = new Incident(incidentIdCounter++, SECTORS[sIdx], desc, sev, loc);
        avlTree.insert(incident);

        Complaint dummy = new Complaint(incident.id, "ADMIN", incident.sector, incident.description, sev, loc);
        bst.insert(dummy);
        fenwick.update(sIdx + 1, 1);

        // Save to DB
        try { incidentDAO.insert(incident); } catch (Exception e) { System.out.println("  [DB] Save failed: " + e.getMessage()); }

        System.out.println("  ✔ Incident added: " + incident);
        System.out.println("  [AVL Tree] Total records: " + avlTree.size());
    }

    // 2. searchIncident
    private void searchIncident(Scanner scanner) {
        System.out.print("\nEnter Incident ID to search: ");
        int id = readInt(scanner, 1, Integer.MAX_VALUE);
        Incident found = avlTree.search(id);
        if (found != null)
            System.out.println("  [AVL Search] Found: " + found);
        else
            System.out.println("  [AVL Search] Incident ID " + id + " not found.");
    }

    // 3. deleteIncident
    private void deleteIncident(Scanner scanner) {
        System.out.print("\nEnter Incident ID to delete: ");
        int id = readInt(scanner, 1, Integer.MAX_VALUE);
        boolean deleted = avlTree.delete(id);
        if (deleted) {
            // Delete from DB
            try { incidentDAO.delete(id); } catch (Exception e) { System.out.println("  [DB] Delete failed: " + e.getMessage()); }
            System.out.println("  [AVL Delete] Incident " + id + " removed and tree rebalanced.");
        } else {
            System.out.println("  [AVL Delete] Incident " + id + " not found.");
        }
    }

    // 4. viewAllIncidents
    private void viewAllIncidents() {
        System.out.println("\n--- All Incidents (In-Order by ID) ---");
        if (avlTree.isEmpty()) {
            System.out.println("  No incidents recorded yet.");
            return;
        }
        avlTree.inOrder();
    }

    // 5. btreeBulkInsert
    private void btreeBulkInsert() {
        System.out.println("\n--- B-Tree Bulk Insert (CO2) ---");
        List<Complaint> complaints = new ArrayList<>();
        complaints.add(new Complaint(complaintIdCounter++, "C001", "Public Complaints", "Garbage not collected", 3, "Zone-A"));
        complaints.add(new Complaint(complaintIdCounter++, "C002", "Traffic & Roads",   "Pothole on main road",  4, "Zone-B"));
        complaints.add(new Complaint(complaintIdCounter++, "C003", "Infrastructure",    "Water pipe broken",     5, "Zone-C"));
        complaints.add(new Complaint(complaintIdCounter++, "C004", "Public Complaints", "Street light out",      2, "Zone-D"));
        complaints.add(new Complaint(complaintIdCounter++, "C005", "Public Complaints", "Noise complaint",       2, "Zone-A"));

        bTree.bulkInsert(complaints);
        for (Complaint c : complaints) bPlusTree.insert(c.complaintId, c);

        // Save to DB
        for (Complaint c : complaints) {
            try { complaintDAO.insert(c); } catch (Exception e) { System.out.println("  [DB] Save failed: " + e.getMessage()); }
        }
    }

    // 6. bplusRangeQuery
    private void bplusRangeQuery(Scanner scanner) {
        System.out.println("\n--- B+ Tree Range Query (CO2) ---");
        System.out.print("From Complaint ID: ");
        int from = readInt(scanner, 0, Integer.MAX_VALUE);
        System.out.print("To Complaint ID: ");
        int to = readInt(scanner, 0, Integer.MAX_VALUE);

        List<Complaint> results = bPlusTree.rangeQuery(from, to);
        if (results.isEmpty()) {
            System.out.println("  No complaints found in range [" + from + ", " + to + "].");
            System.out.println("  Tip: Run 'Bulk Insert Complaints' first (option 5).");
        } else {
            System.out.println("  [B+ Tree] Complaints in range [" + from + ", " + to + "]:");
            for (Complaint c : results)
                System.out.println("    " + c);
        }
    }

    // 7. fenwickQuery
    private void fenwickQuery(Scanner scanner) {
        System.out.println("\n--- Fenwick Tree Zone Stats (CO2) ---");
        System.out.println("  Zones (1=Traffic, 2=Complaints, 3=Emergency, 4=Infrastructure, 5=Healthcare, 6=Surveillance)");
        System.out.print("  Cumulative complaints up to zone index: ");
        int zoneIdx = readInt(scanner, 1, 6);
        int total = fenwick.fenwickQueryTotal(zoneIdx);
        System.out.println("  [fenwickQueryTotal] Total complaints in zones 1 to " + zoneIdx + ": " + total);

        System.out.print("  Range query — from zone: ");
        int l = readInt(scanner, 1, 6);
        System.out.print("  to zone: ");
        int r = readInt(scanner, l, 6);
        System.out.println("  [Fenwick] Complaints in zone range [" + l + ", " + r + "]: " + fenwick.rangeQuery(l, r));
    }

    // 8. mergeSortReports
    private void mergeSortReports() {
        System.out.println("\n--- Merge Sort Audit Reports (CO5) ---");
        Incident[] sample = {
            new Incident(101, "Traffic & Roads", "Road accident on highway", 4, "Zone-5"),
            new Incident(102, "Emergency Alerts", "Gas leak reported",       5, "Zone-2"),
            new Incident(103, "Public Complaints", "Noise complaint",        2, "Zone-8"),
            new Incident(104, "Infrastructure", "Power outage",              3, "Zone-1"),
        };
        sample[0].timestamp = 1000;
        sample[1].timestamp = 500;
        sample[2].timestamp = 2000;
        sample[3].timestamp = 750;

        System.out.println("  Before sort:");
        for (Incident i : sample) System.out.println("    ts=" + i.timestamp + " " + i);

        SortingUtils.mergeSortReports(sample);

        System.out.println("  After Merge Sort (by timestamp):");
        for (Incident i : sample) System.out.println("    ts=" + i.timestamp + " " + i);
    }

    // 9. zeroOneKnapsackDemo
    private void zeroOneKnapsackDemo(Scanner scanner) {
        System.out.println("\n--- 0/1 Knapsack Budget Planner (CO6) ---");
        List<RepairTask> tasks = new ArrayList<>();
        tasks.add(new RepairTask("Road Resurfacing (Zone-A)",  30, 50));
        tasks.add(new RepairTask("Water Pipeline Repair",      20, 40));
        tasks.add(new RepairTask("Street Light Replacement",   10, 25));
        tasks.add(new RepairTask("Bridge Maintenance",         40, 60));
        tasks.add(new RepairTask("Drainage System Overhaul",   25, 35));

        System.out.println("  Available repair tasks:");
        for (RepairTask t : tasks) System.out.println("    " + t);

        System.out.print("  Enter budget: ");
        int budget = readInt(scanner, 1, 1000);
        GreedyDP.zeroOneKnapsack(tasks, budget);
    }

    // 10. generateSectorReport
    private void generateSectorReport(Scanner scanner) {
        System.out.println("\n--- Generate Sector Report ---");
        for (int i = 0; i < SECTORS.length; i++)
            System.out.println("  " + (i + 1) + ". " + SECTORS[i]);
        System.out.print("Select sector: ");
        int sIdx = readInt(scanner, 1, 6) - 1;
        String sector = SECTORS[sIdx];

        System.out.println("\n  ══════════════════════════════════════════");
        System.out.println("  SECTOR REPORT: " + sector);
        System.out.println("  ══════════════════════════════════════════");
        System.out.println("  Total AVL Incidents: " + avlTree.size());
        System.out.println("  Zone Complaints (Fenwick): " + fenwick.prefixQuery(sIdx + 1));
        System.out.println("  All incidents (AVL in-order):");
        avlTree.inOrder();
        System.out.println("  ══════════════════════════════════════════");
    }

    private int readInt(Scanner scanner, int min, int max) {
        while (true) {
            try {
                String line = scanner.nextLine().trim();
                int val = Integer.parseInt(line);
                if (val >= min && val <= max) return val;
                System.out.print("  Please enter a value between " + min + " and " + max + ": ");
            } catch (NumberFormatException e) {
                System.out.print("  Invalid input. Enter a number: ");
            }
        }
    }
}
