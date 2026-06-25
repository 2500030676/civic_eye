package civiceye.util;

/**
 * Fenwick Tree (Binary Indexed Tree) — CO2
 * Cumulative sector/zone statistics — O(log n) point update and prefix query.
 */
public class FenwickTree {

    private int[] tree;
    private int n;

    public FenwickTree(int n) {
        this.n = n;
        tree = new int[n + 1];
    }

    /** Add delta to index i (1-indexed) */
    public void update(int i, int delta) {
        for (; i <= n; i += i & (-i))
            tree[i] += delta;
    }

    /** Prefix sum from 1 to i */
    public int prefixQuery(int i) {
        int sum = 0;
        for (; i > 0; i -= i & (-i))
            sum += tree[i];
        return sum;
    }

    /** Range sum from l to r */
    public int rangeQuery(int l, int r) {
        if (l > r) return 0;
        return prefixQuery(r) - prefixQuery(l - 1);
    }

    /**
     * fenwickQueryTotal(zone) — as named in document key functions (Admin Module)
     * Returns cumulative complaint count up to a given zone index (1-indexed).
     */
    public int fenwickQueryTotal(int zone) {
        return prefixQuery(zone);
    }

    /**
     * fenwickPointUpdate(dateIdx, delta) — as named in document key functions (Zone Supervisor)
     * Logs a new complaint occurrence at a date/zone index.
     */
    public void fenwickPointUpdate(int dateIdx, int delta) {
        update(dateIdx, delta);
    }

    /**
     * fenwickPrefixQuery(dateIdx) — as named in document key functions (Zone Supervisor)
     * Cumulative complaint count up to a given date index.
     */
    public int fenwickPrefixQuery(int dateIdx) {
        return prefixQuery(dateIdx);
    }

    public int size() { return n; }
}
