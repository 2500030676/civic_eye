package civiceye.util;

import civiceye.model.RepairTask;
import civiceye.model.Deployment;
import java.util.*;

/**
 * Greedy & Dynamic Programming — CO6
 * 0/1 Knapsack, Fractional Knapsack, Activity Selection, LIS
 */
public class GreedyDP {

    // ---------------------------------------------------------------
    // 0/1 Knapsack — CO6: Budget-optimal infrastructure repair selection
    // ---------------------------------------------------------------
    public static List<RepairTask> zeroOneKnapsack(List<RepairTask> tasks, int budget) {
        int n = tasks.size();
        int[][] dp = new int[n + 1][budget + 1];

        for (int i = 1; i <= n; i++) {
            RepairTask t = tasks.get(i - 1);
            for (int w = 0; w <= budget; w++) {
                dp[i][w] = dp[i - 1][w];
                if (t.cost <= w)
                    dp[i][w] = Math.max(dp[i][w], dp[i - 1][w - t.cost] + t.value);
            }
        }

        // Traceback
        List<RepairTask> selected = new ArrayList<>();
        int w = budget;
        for (int i = n; i > 0; i--) {
            if (dp[i][w] != dp[i - 1][w]) {
                selected.add(tasks.get(i - 1));
                w -= tasks.get(i - 1).cost;
            }
        }

        System.out.println("  [0/1 Knapsack] Budget: " + budget
                + " | Max Value: " + dp[n][budget]);
        System.out.println("  Selected repair tasks:");
        for (RepairTask t : selected)
            System.out.println("    " + t);
        return selected;
    }

    // ---------------------------------------------------------------
    // Fractional Knapsack — CO6: Divisible emergency supply allocation
    // ---------------------------------------------------------------
    public static class Supply {
        public String name;
        public double weight, value;
        public Supply(String name, double weight, double value) {
            this.name = name; this.weight = weight; this.value = value;
        }
    }

    public static double fractionalKnapsack(List<Supply> supplies, double capacity) {
        // Sort by value/weight ratio descending
        supplies.sort((a, b) -> Double.compare(b.value / b.weight, a.value / a.weight));
        double totalValue = 0;
        System.out.println("  [Fractional Knapsack] Capacity: " + capacity);
        for (Supply s : supplies) {
            if (capacity <= 0) break;
            double take = Math.min(s.weight, capacity);
            double val = take * (s.value / s.weight);
            totalValue += val;
            capacity -= take;
            System.out.printf("    Take %.2f of '%s' → value: %.2f%n", take, s.name, val);
        }
        System.out.printf("  [Fractional Knapsack] Total value: %.2f%n", totalValue);
        return totalValue;
    }

    // ---------------------------------------------------------------
    // Activity Selection — CO6: Max non-overlapping team deployments
    // ---------------------------------------------------------------
    public static List<Deployment> activitySelection(List<Deployment> deployments) {
        // Sort by finish time
        List<Deployment> sorted = new ArrayList<>(deployments);
        Collections.sort(sorted);

        List<Deployment> selected = new ArrayList<>();
        int lastEnd = -1;

        System.out.println("  [Activity Selection] Scheduling non-overlapping deployments:");
        for (Deployment d : sorted) {
            if (d.start >= lastEnd) {
                selected.add(d);
                lastEnd = d.end;
                System.out.println("    ✔ " + d);
            } else {
                System.out.println("    ✘ CONFLICT: " + d);
            }
        }
        System.out.println("  [Activity Selection] Max deployments: " + selected.size());
        return selected;
    }

    // ---------------------------------------------------------------
    // LIS (Longest Increasing Subsequence) — CO6: Detect rising incident trends
    // ---------------------------------------------------------------
    public static int lisIncidentTrend(int[] monthlyCounts) {
        int n = monthlyCounts.length;
        int[] dp = new int[n];
        Arrays.fill(dp, 1);
        int maxLen = 1;
        int[] prev = new int[n];
        Arrays.fill(prev, -1);
        int lisEnd = 0;

        for (int i = 1; i < n; i++) {
            for (int j = 0; j < i; j++) {
                if (monthlyCounts[j] < monthlyCounts[i] && dp[j] + 1 > dp[i]) {
                    dp[i] = dp[j] + 1;
                    prev[i] = j;
                }
            }
            if (dp[i] > maxLen) { maxLen = dp[i]; lisEnd = i; }
        }

        // Reconstruct
        List<Integer> lis = new ArrayList<>();
        for (int at = lisEnd; at != -1; at = prev[at]) lis.add(0, monthlyCounts[at]);

        System.out.println("  [LIS] Monthly incident counts: " + Arrays.toString(monthlyCounts));
        System.out.println("  [LIS] Longest rising trend: " + lis + " (length: " + maxLen + ")");
        return maxLen;
    }
}
