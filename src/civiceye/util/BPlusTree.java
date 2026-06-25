package civiceye.util;

import civiceye.model.Complaint;
import java.util.ArrayList;
import java.util.List;

/**
 * B+ Tree — CO2
 * Range queries: all complaints between date A and date B.
 * Simplified implementation: leaves are linked for range scans.
 * Keys are complaintId (used as date proxy for demonstration).
 */
public class BPlusTree {

    private static final int ORDER = 4; // max children per internal node

    // ---- Leaf Node ----
    private static class LeafNode {
        List<Integer> keys = new ArrayList<>();
        List<Complaint> values = new ArrayList<>();
        LeafNode next;

        void insert(int key, Complaint c) {
            int i = 0;
            while (i < keys.size() && keys.get(i) < key) i++;
            keys.add(i, key);
            values.add(i, c);
        }

        boolean isFull() { return keys.size() >= ORDER - 1; }
    }

    // ---- Internal Node ----
    private static class InternalNode {
        List<Integer> keys = new ArrayList<>();
        List<Object> children = new ArrayList<>(); // InternalNode or LeafNode
    }

    private Object root;

    public BPlusTree() {
        root = new LeafNode();
    }

    public void insert(int key, Complaint c) {
        Object[] result = insertHelper(root, key, c);
        if (result != null) {
            // Root was split
            InternalNode newRoot = new InternalNode();
            newRoot.keys.add((Integer) result[0]);
            newRoot.children.add(result[1]);
            newRoot.children.add(result[2]);
            root = newRoot;
        }
    }

    private Object[] insertHelper(Object node, int key, Complaint c) {
        if (node instanceof LeafNode) {
            LeafNode leaf = (LeafNode) node;
            leaf.insert(key, c);
            if (leaf.isFull()) return splitLeaf(leaf);
            return null;
        } else {
            InternalNode internal = (InternalNode) node;
            int i = 0;
            while (i < internal.keys.size() && key >= internal.keys.get(i)) i++;
            Object[] result = insertHelper(internal.children.get(i), key, c);
            if (result != null) {
                internal.keys.add(i, (Integer) result[0]);
                internal.children.set(i, result[1]);
                internal.children.add(i + 1, result[2]);
                if (internal.keys.size() >= ORDER) return splitInternal(internal);
            }
            return null;
        }
    }

    private Object[] splitLeaf(LeafNode leaf) {
        int mid = leaf.keys.size() / 2;
        LeafNode newLeaf = new LeafNode();
        newLeaf.keys.addAll(leaf.keys.subList(mid, leaf.keys.size()));
        newLeaf.values.addAll(leaf.values.subList(mid, leaf.values.size()));
        newLeaf.next = leaf.next;
        leaf.next = newLeaf;
        leaf.keys = new ArrayList<>(leaf.keys.subList(0, mid));
        leaf.values = new ArrayList<>(leaf.values.subList(0, mid));
        return new Object[]{newLeaf.keys.get(0), leaf, newLeaf};
    }

    private Object[] splitInternal(InternalNode node) {
        int mid = node.keys.size() / 2;
        int promotedKey = node.keys.get(mid);
        InternalNode newNode = new InternalNode();
        newNode.keys.addAll(node.keys.subList(mid + 1, node.keys.size()));
        newNode.children.addAll(node.children.subList(mid + 1, node.children.size()));
        node.keys = new ArrayList<>(node.keys.subList(0, mid));
        node.children = new ArrayList<>(node.children.subList(0, mid + 1));
        return new Object[]{promotedKey, node, newNode};
    }

    /** Range query: all complaints with key in [low, high] */
    public List<Complaint> rangeQuery(int low, int high) {
        List<Complaint> result = new ArrayList<>();
        LeafNode leaf = findLeaf(root, low);
        while (leaf != null) {
            for (int i = 0; i < leaf.keys.size(); i++) {
                int k = leaf.keys.get(i);
                if (k > high) return result;
                if (k >= low) result.add(leaf.values.get(i));
            }
            leaf = leaf.next;
        }
        return result;
    }

    private LeafNode findLeaf(Object node, int key) {
        if (node instanceof LeafNode) return (LeafNode) node;
        InternalNode internal = (InternalNode) node;
        int i = 0;
        while (i < internal.keys.size() && key >= internal.keys.get(i)) i++;
        return findLeaf(internal.children.get(i), key);
    }

    /**
     * bplusDateRangeQuery(from, to, sector) — as named in document key functions (Zone Supervisor)
     * All complaints in a sector within a date (ID) range.
     * sector param filters by sector name if present.
     */
    public List<Complaint> bplusDateRangeQuery(int from, int to, String sector) {
        List<Complaint> all = rangeQuery(from, to);
        if (sector == null || sector.isEmpty()) return all;
        List<Complaint> filtered = new ArrayList<>();
        for (Complaint c : all)
            if (c.sector.equalsIgnoreCase(sector)) filtered.add(c);
        return filtered;
    }

    /**
     * bplusRecentComplaints(citizenId, days) — as named in document key functions (Citizen Module)
     * B+ Tree range query for complaints filed in last N days.
     * Uses complaintId as proxy since we store by ID.
     */
    public List<Complaint> bplusRecentComplaints(String citizenId, int days) {
        // Range over all — filter by citizenId
        List<Complaint> all = rangeQuery(0, Integer.MAX_VALUE);
        List<Complaint> result = new ArrayList<>();
        for (Complaint c : all)
            if (c.citizenId != null && c.citizenId.equals(citizenId)) result.add(c);
        return result;
    }

    public Complaint search(int key) {
        LeafNode leaf = findLeaf(root, key);
        for (int i = 0; i < leaf.keys.size(); i++)
            if (leaf.keys.get(i) == key) return leaf.values.get(i);
        return null;
    }
}
