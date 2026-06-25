package civiceye.main;

import civiceye.admin.AdminModule;
import civiceye.citizen.CitizenModule;
import civiceye.dispatcher.EmergencyDispatcherModule;
import civiceye.officer.FieldOfficerModule;
import civiceye.supervisor.ZoneSupervisorModule;

import java.util.Scanner;

/**
 * ╔═══════════════════════════════════════════════════════════════════╗
 * ║          CivicEye — Smart City Incident Monitoring System        ║
 * ║                         TEAM-07                                  ║
 * ║  PRASANTHI LAKSHMI  · BHARATHI SREE  · HUNCY JOYCE  · ANKITA    ║
 * ╠═══════════════════════════════════════════════════════════════════╣
 * ║  MODULE 1  Admin              → CO1, CO2, CO5, CO6               ║
 * ║  MODULE 2  Citizen            → CO1, CO2, CO5                    ║
 * ║  MODULE 3  Field Officer      → CO3, CO4, CO5                    ║
 * ║  MODULE 4  Zone Supervisor    → CO2, CO3, CO5, CO6               ║
 * ║  MODULE 5  Emergency Dispatcher → CO3, CO4, CO5, CO6             ║
 * ╚═══════════════════════════════════════════════════════════════════╝
 *
 * City Sectors:
 *   Traffic & Road Incidents | Public Complaints | Emergency Alerts
 *   Infrastructure & Utilities | Healthcare & Ambulance | Surveillance & Safety
 *
 * DSA Coverage:
 *   CO1: BST, AVL Tree
 *   CO2: B-Tree, B+ Tree, Segment Tree, Fenwick Tree
 *   CO3: Graph, BFS, DFS, MST (Kruskal)
 *   CO4: Dijkstra, Bellman-Ford, Floyd-Warshall, Topological Sort
 *   CO5: Merge Sort, Quick Sort, Heap Sort, Radix Sort, Counting Sort
 *   CO6: Activity Selection, Fractional Knapsack, 0/1 Knapsack, LIS
 */
public class CivicEyeMain {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        printBanner();

        AdminModule          admin      = new AdminModule();
        CitizenModule        citizen    = new CitizenModule();
        FieldOfficerModule   officer    = new FieldOfficerModule();
        ZoneSupervisorModule supervisor = new ZoneSupervisorModule();
        EmergencyDispatcherModule dispatcher = new EmergencyDispatcherModule();

        boolean running = true;
        while (running) {
            printMainMenu();
            System.out.print("Select module: ");
            String input = scanner.nextLine().trim();

            switch (input) {
                case "1": admin.run(scanner);      break;
                case "2": citizen.run(scanner);    break;
                case "3": officer.run(scanner);    break;
                case "4": supervisor.run(scanner); break;
                case "5": dispatcher.run(scanner); break;
                case "6": printDSAMapping();       break;
                case "0":
                    System.out.println("\n  Exiting CivicEye. Stay safe!");
                    running = false;
                    break;
                default:
                    System.out.println("  Invalid option. Enter 0-6.");
            }
        }
        scanner.close();
    }

    private static void printBanner() {
        System.out.println("╔══════════════════════════════════════════════════════════════════╗");
        System.out.println("║    ██████╗██╗██╗   ██╗██╗ ██████╗    ███████╗██╗   ██╗███████╗ ║");
        System.out.println("║   ██╔════╝██║██║   ██║██║██╔════╝    ██╔════╝╚██╗ ██╔╝██╔════╝ ║");
        System.out.println("║   ██║     ██║██║   ██║██║██║         █████╗   ╚████╔╝ █████╗   ║");
        System.out.println("║   ██║     ██║╚██╗ ██╔╝██║██║         ██╔══╝    ╚██╔╝  ██╔══╝   ║");
        System.out.println("║   ╚██████╗██║ ╚████╔╝ ██║╚██████╗   ███████╗   ██║   ███████╗ ║");
        System.out.println("║    ╚═════╝╚═╝  ╚═══╝  ╚═╝ ╚═════╝   ╚══════╝   ╚═╝   ╚══════╝ ║");
        System.out.println("╠══════════════════════════════════════════════════════════════════╣");
        System.out.println("║        Smart City Incident Monitoring & Response System          ║");
        System.out.println("║                       TEAM-07 | KL University                   ║");
        System.out.println("║  PRASANTHI LAKSHMI · BHARATHI SREE · HUNCY JOYCE · ANKITA KUMARI║");
        System.out.println("╚══════════════════════════════════════════════════════════════════╝");
        System.out.println();
        System.out.println("  City Sectors: Traffic | Complaints | Emergency | Infrastructure |");
        System.out.println("                Healthcare | Surveillance");
        System.out.println();
    }

    private static void printMainMenu() {
        System.out.println("╔══════════════════════════════════════════════════╗");
        System.out.println("║              CIVICEYE — MAIN MENU               ║");
        System.out.println("╠══════════════════════════════════════════════════╣");
        System.out.println("║  1. Admin Module           (CO1, CO2, CO5, CO6) ║");
        System.out.println("║  2. Citizen Module         (CO1, CO2, CO5)      ║");
        System.out.println("║  3. Field Response Officer (CO3, CO4, CO5)      ║");
        System.out.println("║  4. Zone Supervisor        (CO2, CO3, CO5, CO6) ║");
        System.out.println("║  5. Emergency Dispatcher   (CO3, CO4, CO5, CO6) ║");
        System.out.println("║  6. View DSA–CO Mapping                         ║");
        System.out.println("║  0. Exit                                        ║");
        System.out.println("╚══════════════════════════════════════════════════╝");
    }

    private static void printDSAMapping() {
        System.out.println();
        System.out.println("╔══════════════════════════════════════════════════════════════════════════════╗");
        System.out.println("║                    CivicEye — DSA to CO Master Mapping                     ║");
        System.out.println("╠══════╦══════════════════════════════╦════════════════╦═════════════════╦═════╣");
        System.out.println("║ CO   ║ DSA Topic                    ║ Module(s)      ║ Sector(s)       ║ O() ║");
        System.out.println("╠══════╬══════════════════════════════╬════════════════╬═════════════════╬═════╣");
        System.out.println("║ CO1  ║ BST & AVL Tree               ║ Admin, Citizen ║ Complaints, All ║logn ║");
        System.out.println("║ CO2  ║ B-Tree, B+Tree, SegTree, BIT ║ Admin, Citizen,║ All Sectors     ║logn ║");
        System.out.println("║      ║                              ║ ZoneSupervisor ║                 ║     ║");
        System.out.println("║ CO3  ║ Graph, BFS, DFS, MST         ║ Dispatcher     ║ Emg, Traffic,   ║ V+E ║");
        System.out.println("║      ║                              ║                ║ Surveillance    ║     ║");
        System.out.println("║ CO4  ║ Dijkstra, Bellman-Ford,      ║ FieldOfficer,  ║ Traffic, Health,║logV ║");
        System.out.println("║      ║ Floyd-Warshall, TopoSort     ║ Dispatcher     ║ Emergency       ║     ║");
        System.out.println("║ CO5  ║ Merge, Quick, Heap,          ║ Admin, Citizen,║ All Sectors     ║nlogn║");
        System.out.println("║      ║ Radix, Counting Sort         ║ Officer, Disp  ║                 ║     ║");
        System.out.println("║ CO6  ║ ActivitySelect, 0/1Knapsack, ║ Admin, Superv, ║ All Sectors     ║nlogn║");
        System.out.println("║      ║ FracKnapsack, LIS            ║ Dispatcher     ║                 ║     ║");
        System.out.println("╚══════╩══════════════════════════════╩════════════════╩═════════════════╩═════╝");
        System.out.println();
    }
}
