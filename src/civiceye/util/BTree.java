package civiceye.util;

import civiceye.model.Complaint;
import java.util.ArrayList;
import java.util.List;

/**
 * B-Tree (Order t) — CO2
 * Disk-optimized indexing for millions of complaint records.
 * Minimum degree t = 3 (each node can hold 2t-1 = 5 keys).
 */
public class BTree {

    private static final int T = 3; // minimum degree

    private static class BNode {
        int n;                    // current number of keys
        int[] keys;
        Complaint[] values;
        BNode[] children;
        boolean isLeaf;

        BNode(boolean isLeaf) {
            this.isLeaf = isLeaf;
            keys = new int[2 * T - 1];
            values = new Complaint[2 * T - 1];
            children = new BNode[2 * T];
            n = 0;
        }
    }

    private BNode root;

    public BTree() {
        root = new BNode(true);
    }

    public void insert(Complaint c) {
        BNode r = root;
        if (r.n == 2 * T - 1) {
            BNode s = new BNode(false);
            root = s;
            s.children[0] = r;
            splitChild(s, 0, r);
            insertNonFull(s, c);
        } else {
            insertNonFull(r, c);
        }
    }

    private void insertNonFull(BNode x, Complaint c) {
        int i = x.n - 1;
        if (x.isLeaf) {
            while (i >= 0 && c.complaintId < x.keys[i]) {
                x.keys[i + 1] = x.keys[i];
                x.values[i + 1] = x.values[i];
                i--;
            }
            x.keys[i + 1] = c.complaintId;
            x.values[i + 1] = c;
            x.n++;
        } else {
            while (i >= 0 && c.complaintId < x.keys[i]) i--;
            i++;
            if (x.children[i].n == 2 * T - 1) {
                splitChild(x, i, x.children[i]);
                if (c.complaintId > x.keys[i]) i++;
            }
            insertNonFull(x.children[i], c);
        }
    }

    private void splitChild(BNode x, int i, BNode y) {
        BNode z = new BNode(y.isLeaf);
        z.n = T - 1;
        for (int j = 0; j < T - 1; j++) {
            z.keys[j] = y.keys[j + T];
            z.values[j] = y.values[j + T];
        }
        if (!y.isLeaf)
            for (int j = 0; j < T; j++)
                z.children[j] = y.children[j + T];
        y.n = T - 1;
        for (int j = x.n; j >= i + 1; j--)
            x.children[j + 1] = x.children[j];
        x.children[i + 1] = z;
        for (int j = x.n - 1; j >= i; j--) {
            x.keys[j + 1] = x.keys[j];
            x.values[j + 1] = x.values[j];
        }
        x.keys[i] = y.keys[T - 1];
        x.values[i] = y.values[T - 1];
        x.n++;
    }

    public Complaint search(int id) {
        return search(root, id);
    }

    private Complaint search(BNode x, int id) {
        int i = 0;
        while (i < x.n && id > x.keys[i]) i++;
        if (i < x.n && id == x.keys[i]) return x.values[i];
        if (x.isLeaf) return null;
        return search(x.children[i], id);
    }

    /** Bulk insert */
    public void bulkInsert(List<Complaint> complaints) {
        System.out.println("  [B-Tree] Bulk inserting " + complaints.size() + " complaints...");
        for (Complaint c : complaints) insert(c);
        System.out.println("  [B-Tree] Done. Disk-optimized index built.");
    }

    /** In-order traversal to list all */
    public void inOrder() {
        System.out.println("  [B-Tree In-Order]:");
        inOrder(root);
        System.out.println();
    }

    private void inOrder(BNode x) {
        if (x == null) return;
        for (int i = 0; i < x.n; i++) {
            if (!x.isLeaf) inOrder(x.children[i]);
            System.out.println("    " + x.values[i]);
        }
        if (!x.isLeaf) inOrder(x.children[x.n]);
    }
}
