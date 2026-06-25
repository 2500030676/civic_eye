package civiceye.citizen;

import civiceye.model.Complaint;
import civiceye.util.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * MODULE 2 — Citizen / Public User
 * Sectors: Public Complaints · Traffic & Roads · Infrastructure
 * DSA: BST, AVL Tree (Complaint AVL), B+ Tree, In-Order Traversal, Quick Sort, Radix Sort
 * CO Mapping: CO1, CO2, CO5
 */
public class CitizenModule {

    private final BST        complaintBST = new BST();
    private final BPlusTree  bPlusTree    = new BPlusTree();
    private int complaintCounter = 3001;
    private final ComplaintDAO complaintDAO = new ComplaintDAO(); // DB

    public void run(Scanner scanner) {
        System.out.println("\n╔══════════════════════════════════════════════════╗");
        System.out.println("║    MODULE 2 — CITIZEN / PUBLIC USER             ║");
        System.out.println("║  Sectors: Complaints, Traffic, Infrastructure   ║");
        System.out.println("║  CO1, CO2, CO5                                  ║");
        System.out.println("╚══════════════════════════════════════════════════╝");

        boolean running = true;
        while (running) {
            printMenu();
            System.out.print("Enter choice: ");
            String input = scanner.nextLine().trim();
            switch (input) {
                case "1": fileComplaint(scanner);          break;
                case "2": trackComplaint(scanner);         break;
                case "3": viewHistory(scanner);            break;
                case "4": searchNearbyIncidents(scanner);  break;
                case "5": bplusRecentComplaints(scanner);  break;
                case "6": quickSortByUrgency();            break;
                case "7": radixSortByRefNumber();          break;
                case "8": updateComplaintStatus(scanner);  break;
                case "0": running = false;                 break;
                default:  System.out.println("  Invalid option.");
            }
        }
    }

    private void printMenu() {
        System.out.println("\n┌─── CITIZEN MENU ─────────────────────────────────┐");
        System.out.println("│  1. File Complaint          (BST/AVL — CO1)      │");
        System.out.println("│  2. Track Complaint         (BST Search — CO1)   │");
        System.out.println("│  3. View Complaint History  (In-Order — CO1)     │");
        System.out.println("│  4. Search Nearby Incidents (BST Range — CO1)    │");
        System.out.println("│  5. Recent Complaints       (B+ Tree — CO2)      │");
        System.out.println("│  6. Sort by Urgency         (Quick Sort — CO5)   │");
        System.out.println("│  7. Sort by Ref Number      (Radix Sort — CO5)   │");
        System.out.println("│  8. Update Complaint Status                      │");
        System.out.println("│  0. Back to Main Menu                            │");
        System.out.println("└──────────────────────────────────────────────────┘");
    }

    // 1. fileComplaint
    private void fileComplaint(Scanner scanner) {
        System.out.println("\n--- File a Complaint ---");
        System.out.print("Your Citizen ID: ");
        String citizenId = scanner.nextLine().trim();

        System.out.println("Sectors: 1-Public Complaints  2-Traffic & Roads  3-Infrastructure");
        System.out.print("Select sector (1-3): ");
        String[] sectors = {"Public Complaints", "Traffic & Roads", "Infrastructure"};
        int sIdx = readInt(scanner, 1, 3) - 1;

        System.out.print("Description: ");
        String desc = scanner.nextLine().trim();

        System.out.print("Priority (1-5): ");
        int priority = readInt(scanner, 1, 5);

        System.out.print("Location: ");
        String loc = scanner.nextLine().trim();

        int cid = complaintCounter++;
        Complaint c = new Complaint(cid, citizenId, sectors[sIdx], desc, priority, loc);
        complaintBST.insert(c);
        bPlusTree.insert(cid, c);

        // Save to DB
        try { complaintDAO.insert(c); } catch (Exception e) { System.out.println("  [DB] Save failed: " + e.getMessage()); }

        System.out.println("  ✔ Complaint filed: " + c);
        System.out.println("  [BST] Complaint indexed at ID: " + cid);
    }

    // 2. trackComplaint
    private void trackComplaint(Scanner scanner) {
        System.out.print("\nEnter Complaint ID to track: ");
        int id = readInt(scanner, 1, Integer.MAX_VALUE);
        Complaint c = complaintBST.search(id);
        if (c != null)
            System.out.println("  [BST Search O(log n)] Status: " + c);
        else
            System.out.println("  Complaint ID " + id + " not found.");
    }

    // 3. viewHistory (in-order traversal)
    private void viewHistory(Scanner scanner) {
        System.out.print("\nEnter Citizen ID for history: ");
        String citizenId = scanner.nextLine().trim();
        System.out.println("  [In-Order Traversal] Complaint history for: " + citizenId);
        List<Complaint> all = complaintBST.inOrderTraversal();
        boolean found = false;
        for (Complaint c : all) {
            if (c.citizenId.equals(citizenId)) {
                System.out.println("    " + c);
                found = true;
            }
        }
        if (!found) System.out.println("  No complaints found for citizen: " + citizenId);
    }

    // 4. searchNearbyIncidents (BST range search)
    private void searchNearbyIncidents(Scanner scanner) {
        System.out.println("\n--- Search Nearby Incidents (BST Range Search) ---");
        System.out.print("From Complaint ID: ");
        int from = readInt(scanner, 1, Integer.MAX_VALUE);
        System.out.print("To Complaint ID: ");
        int to = readInt(scanner, 1, Integer.MAX_VALUE);

        List<Complaint> results = complaintBST.rangeSearch(from, to);
        System.out.println("  [BST Range Search] Incidents in range [" + from + ", " + to + "]:");
        if (results.isEmpty())
            System.out.println("  No incidents found in that range.");
        else
            for (Complaint c : results) System.out.println("    " + c);
    }

    // 5. bplusRecentComplaints
    private void bplusRecentComplaints(Scanner scanner) {
        System.out.println("\n--- B+ Tree Recent Complaints (CO2) ---");
        System.out.print("From Complaint ID: ");
        int from = readInt(scanner, 1, Integer.MAX_VALUE);
        System.out.print("To Complaint ID: ");
        int to = readInt(scanner, 1, Integer.MAX_VALUE);
        List<Complaint> results = bPlusTree.rangeQuery(from, to);
        System.out.println("  [B+ Tree] Results:");
        if (results.isEmpty())
            System.out.println("  No complaints in that range. File some complaints first.");
        else
            for (Complaint c : results) System.out.println("    " + c);
    }

    // 6. quickSortByUrgency
    private void quickSortByUrgency() {
        System.out.println("\n--- Quick Sort by Urgency (CO5) ---");
        List<Complaint> all = complaintBST.inOrderTraversal();
        if (all.isEmpty()) {
            System.out.println("  No complaints to sort. File some first.");
            return;
        }
        Complaint[] arr = all.toArray(new Complaint[0]);
        SortingUtils.quickSortByUrgency(arr);
        System.out.println("  Sorted (highest priority first):");
        for (Complaint c : arr) System.out.println("    " + c);
    }

    // 7. radixSortByRefNumber
    private void radixSortByRefNumber() {
        System.out.println("\n--- Radix Sort by Reference Number (CO5) ---");
        List<Complaint> all = complaintBST.inOrderTraversal();
        if (all.isEmpty()) {
            System.out.println("  No complaints to sort.");
            return;
        }
        int[] refs = all.stream().mapToInt(c -> c.complaintId).toArray();
        SortingUtils.radixSortByRefNumber(refs);
    }

    // 8. updateComplaintStatus
    private void updateComplaintStatus(Scanner scanner) {
        System.out.print("\nEnter Complaint ID: ");
        int id = readInt(scanner, 1, Integer.MAX_VALUE);
        Complaint c = complaintBST.search(id);
        if (c == null) {
            System.out.println("  Complaint not found.");
            return;
        }
        System.out.println("  Current status: " + c.status);
        System.out.println("  New status: 1-PENDING  2-IN_PROGRESS  3-RESOLVED  4-REJECTED");
        System.out.print("  Choice: ");
        String[] statuses = {"PENDING", "IN_PROGRESS", "RESOLVED", "REJECTED"};
        int choice = readInt(scanner, 1, 4);
        complaintBST.updateStatus(id, statuses[choice - 1]);

        // Update in DB
        try { complaintDAO.updateStatus(id, statuses[choice - 1]); } catch (Exception e) { System.out.println("  [DB] Update failed: " + e.getMessage()); }

        System.out.println("  ✔ Status updated to: " + statuses[choice - 1]);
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
