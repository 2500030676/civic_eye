package civiceye.util;

import civiceye.model.Incident;

/**
 * Max-Heap Priority Queue — CO5 (used in Field Officer & Dispatcher)
 * Always returns the highest-severity (most urgent) incident.
 */
public class IncidentMaxHeap {

    private Incident[] heap;
    private int size;
    private final int capacity;

    public IncidentMaxHeap(int capacity) {
        this.capacity = capacity;
        this.heap = new Incident[capacity];
        this.size = 0;
    }

    private int parent(int i)  { return (i - 1) / 2; }
    private int left(int i)    { return 2 * i + 1; }
    private int right(int i)   { return 2 * i + 2; }

    public void insert(Incident incident) {
        if (size == capacity) {
            System.out.println("  [MaxHeap] Queue full!");
            return;
        }
        heap[size] = incident;
        int i = size++;
        // Bubble up
        while (i > 0 && heap[i].severity > heap[parent(i)].severity) {
            Incident tmp = heap[i]; heap[i] = heap[parent(i)]; heap[parent(i)] = tmp;
            i = parent(i);
        }
    }

    public Incident extractMax() {
        if (size == 0) return null;
        Incident max = heap[0];
        heap[0] = heap[--size];
        heapifyDown(0);
        return max;
    }

    private void heapifyDown(int i) {
        int largest = i;
        int l = left(i), r = right(i);
        if (l < size && heap[l].severity > heap[largest].severity) largest = l;
        if (r < size && heap[r].severity > heap[largest].severity) largest = r;
        if (largest != i) {
            Incident tmp = heap[i]; heap[i] = heap[largest]; heap[largest] = tmp;
            heapifyDown(largest);
        }
    }

    public Incident peek() { return size > 0 ? heap[0] : null; }

    /**
     * heapExtractMax(priorityQueue) — as named in document key functions (Field Officer)
     * Retrieves the most urgent unassigned incident from the queue.
     * This is an alias for extractMax() using the heap itself.
     */
    public Incident heapExtractMax() {
        return extractMax();
    }

    public boolean isEmpty() { return size == 0; }

    public int size() { return size; }

    public void printQueue() {
        System.out.println("  [MaxHeap] Current priority queue (highest severity first):");
        Incident[] copy = heap.clone();
        int s = size;
        IncidentMaxHeap tempHeap = new IncidentMaxHeap(capacity);
        for (int i = 0; i < s; i++) tempHeap.insert(heap[i]);
        while (!tempHeap.isEmpty())
            System.out.println("    " + tempHeap.extractMax());
    }
}
