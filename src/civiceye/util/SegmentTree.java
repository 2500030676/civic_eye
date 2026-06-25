package civiceye.util;

/**
 * Segment Tree — CO2
 * Range queries: total incidents in sub-zone [L, R] in O(log n).
 * Supports point update and range sum query.
 */
public class SegmentTree {

    private int[] tree;
    private int n;

    public SegmentTree(int n) {
        this.n = n;
        tree = new int[4 * n];
    }

    public SegmentTree(int[] data) {
        this.n = data.length;
        tree = new int[4 * n];
        build(data, 1, 0, n - 1);
    }

    private void build(int[] data, int node, int start, int end) {
        if (start == end) {
            tree[node] = data[start];
        } else {
            int mid = (start + end) / 2;
            build(data, 2 * node, start, mid);
            build(data, 2 * node + 1, mid + 1, end);
            tree[node] = tree[2 * node] + tree[2 * node + 1];
        }
    }

    /** Point update: add delta to position idx (0-indexed) */
    public void update(int idx, int delta) {
        update(1, 0, n - 1, idx, delta);
    }

    private void update(int node, int start, int end, int idx, int delta) {
        if (start == end) {
            tree[node] += delta;
        } else {
            int mid = (start + end) / 2;
            if (idx <= mid) update(2 * node, start, mid, idx, delta);
            else            update(2 * node + 1, mid + 1, end, idx, delta);
            tree[node] = tree[2 * node] + tree[2 * node + 1];
        }
    }

    /** Range sum query [l, r] (0-indexed) */
    public int rangeQuery(int l, int r) {
        return rangeQuery(1, 0, n - 1, l, r);
    }

    private int rangeQuery(int node, int start, int end, int l, int r) {
        if (r < start || end < l) return 0;
        if (l <= start && end <= r) return tree[node];
        int mid = (start + end) / 2;
        return rangeQuery(2 * node, start, mid, l, r)
             + rangeQuery(2 * node + 1, mid + 1, end, l, r);
    }

    /**
     * segTreeUpdate(zoneIdx, delta) — as named in document key functions (Zone Supervisor)
     * Updates incident count for a sub-zone in O(log n).
     */
    public void segTreeUpdate(int zoneIdx, int delta) {
        update(zoneIdx, delta);
    }

    /**
     * segTreeRangeQuery(L, R, sector) — as named in document key functions (Zone Supervisor)
     * Returns total incident count for sub-zones L to R.
     * sector param is for semantic clarity; tree stores combined counts.
     */
    public int segTreeRangeQuery(int l, int r, String sector) {
        return rangeQuery(l, r);
    }

    public int size() { return n; }
}
