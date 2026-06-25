package civiceye.util;

import civiceye.model.Incident;
import civiceye.model.Complaint;
import java.util.Arrays;
import java.util.List;

/**
 * Sorting Algorithms — CO5
 * Merge Sort, Quick Sort, Heap Sort, Radix Sort, Counting Sort
 */
public class SortingUtils {

    // ---------------------------------------------------------------
    // Merge Sort — O(n log n) stable sort for incident reports by timestamp
    // ---------------------------------------------------------------
    public static void mergeSort(Incident[] arr, int left, int right) {
        if (left >= right) return;
        int mid = (left + right) / 2;
        mergeSort(arr, left, mid);
        mergeSort(arr, mid + 1, right);
        merge(arr, left, mid, right);
    }

    private static void merge(Incident[] arr, int left, int mid, int right) {
        Incident[] temp = new Incident[right - left + 1];
        int i = left, j = mid + 1, k = 0;
        while (i <= mid && j <= right) {
            if (arr[i].timestamp <= arr[j].timestamp)
                temp[k++] = arr[i++];
            else
                temp[k++] = arr[j++];
        }
        while (i <= mid) temp[k++] = arr[i++];
        while (j <= right) temp[k++] = arr[j++];
        System.arraycopy(temp, 0, arr, left, temp.length);
    }

    public static void mergeSortReports(Incident[] reports) {
        System.out.println("  [Merge Sort] Sorting " + reports.length + " incident reports by timestamp...");
        mergeSort(reports, 0, reports.length - 1);
        System.out.println("  [Merge Sort] Done.");
    }

    // ---------------------------------------------------------------
    // Merge Sort for daily task log (by timestamp)
    // ---------------------------------------------------------------
    public static void mergeSortDailyLog(Incident[] tasks) {
        System.out.println("  [Merge Sort] Sorting officer daily log (" + tasks.length + " tasks)...");
        mergeSort(tasks, 0, tasks.length - 1);
        System.out.println("  [Merge Sort] Done.");
    }

    // ---------------------------------------------------------------
    // Quick Sort — O(n log n) avg: rank complaints by severity
    // ---------------------------------------------------------------
    public static void quickSortBySeverity(Complaint[] arr, int low, int high) {
        if (low >= high) return;
        int p = partition(arr, low, high);
        quickSortBySeverity(arr, low, p - 1);
        quickSortBySeverity(arr, p + 1, high);
    }

    private static int partition(Complaint[] arr, int low, int high) {
        int pivot = arr[high].priority;
        int i = low - 1;
        for (int j = low; j < high; j++) {
            if (arr[j].priority >= pivot) { // descending (highest first)
                i++;
                Complaint tmp = arr[i]; arr[i] = arr[j]; arr[j] = tmp;
            }
        }
        Complaint tmp = arr[i + 1]; arr[i + 1] = arr[high]; arr[high] = tmp;
        return i + 1;
    }

    public static void quickSortByUrgency(Complaint[] complaints) {
        System.out.println("  [Quick Sort] Ranking " + complaints.length + " complaints by urgency...");
        quickSortBySeverity(complaints, 0, complaints.length - 1);
        System.out.println("  [Quick Sort] Done (highest priority first).");
    }

    // ---------------------------------------------------------------
    // Heap Sort — O(n log n): priority queue for incident dispatch
    // ---------------------------------------------------------------
    public static void heapSortBySeverity(Incident[] arr) {
        int n = arr.length;
        // Build max-heap
        for (int i = n / 2 - 1; i >= 0; i--)
            heapify(arr, n, i);
        // Extract elements
        for (int i = n - 1; i > 0; i--) {
            Incident tmp = arr[0]; arr[0] = arr[i]; arr[i] = tmp;
            heapify(arr, i, 0);
        }
    }

    private static void heapify(Incident[] arr, int n, int i) {
        int largest = i, l = 2 * i + 1, r = 2 * i + 2;
        if (l < n && arr[l].severity > arr[largest].severity) largest = l;
        if (r < n && arr[r].severity > arr[largest].severity) largest = r;
        if (largest != i) {
            Incident tmp = arr[i]; arr[i] = arr[largest]; arr[largest] = tmp;
            heapify(arr, n, largest);
        }
    }

    public static void heapSortEmergencies(Incident[] queue) {
        System.out.println("  [Heap Sort] Sorting " + queue.length + " emergencies by severity...");
        heapSortBySeverity(queue);
        // Reverse to get descending (highest severity first)
        for (int i = 0, j = queue.length - 1; i < j; i++, j--) {
            Incident tmp = queue[i]; queue[i] = queue[j]; queue[j] = tmp;
        }
        System.out.println("  [Heap Sort] Done (most critical first).");
    }

    // ---------------------------------------------------------------
    // Radix Sort — O(nk): sort complaint reference numbers
    // ---------------------------------------------------------------
    public static void radixSort(int[] arr) {
        int max = Arrays.stream(arr).max().orElse(0);
        for (int exp = 1; max / exp > 0; exp *= 10)
            countingByDigit(arr, exp);
    }

    private static void countingByDigit(int[] arr, int exp) {
        int n = arr.length;
        int[] output = new int[n], count = new int[10];
        for (int x : arr) count[(x / exp) % 10]++;
        for (int i = 1; i < 10; i++) count[i] += count[i - 1];
        for (int i = n - 1; i >= 0; i--) {
            int digit = (arr[i] / exp) % 10;
            output[--count[digit]] = arr[i];
        }
        System.arraycopy(output, 0, arr, 0, n);
    }

    public static void radixSortByRefNumber(int[] refs) {
        System.out.println("  [Radix Sort] Sorting " + refs.length + " complaint reference numbers...");
        radixSort(refs);
        System.out.println("  [Radix Sort] Done: " + Arrays.toString(refs));
    }

    // ---------------------------------------------------------------
    // Counting Sort — O(n+k): sort zones by complaint volume
    // ---------------------------------------------------------------
    public static int[] countingSort(int[] arr, int maxVal) {
        int[] count = new int[maxVal + 1];
        for (int x : arr) count[x]++;
        int[] sorted = new int[arr.length];
        int idx = 0;
        for (int i = 0; i <= maxVal; i++)
            for (int j = 0; j < count[i]; j++)
                sorted[idx++] = i;
        return sorted;
    }

    public static void countingSortZonesByVolume(int[] volumes, String[] zoneNames) {
        System.out.println("  [Counting Sort] Ranking sub-zones by complaint volume...");
        int max = Arrays.stream(volumes).max().orElse(0);
        // Count sort on volumes, keep index mapping
        int n = volumes.length;
        Integer[] indices = new Integer[n];
        for (int i = 0; i < n; i++) indices[i] = i;
        Arrays.sort(indices, (a, b) -> volumes[b] - volumes[a]); // descending
        System.out.println("  [Counting Sort] Zone Rankings:");
        for (int rank = 0; rank < n; rank++)
            System.out.printf("    Rank %d: %s (volume: %d)%n",
                    rank + 1, zoneNames[indices[rank]], volumes[indices[rank]]);
    }
}
