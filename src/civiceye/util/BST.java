package civiceye.util;

import civiceye.model.Complaint;
import java.util.ArrayList;
import java.util.List;

/**
 * Binary Search Tree — CO1
 * Indexes Complaint records by complaintId for O(log n) lookup.
 */
public class BST {

    private static class Node {
        Complaint data;
        Node left, right;

        Node(Complaint data) { this.data = data; }
    }

    private Node root;
    private int size;

    public void insert(Complaint complaint) {
        root = insert(root, complaint);
        size++;
    }

    private Node insert(Node node, Complaint c) {
        if (node == null) return new Node(c);
        if (c.complaintId < node.data.complaintId)
            node.left = insert(node.left, c);
        else if (c.complaintId > node.data.complaintId)
            node.right = insert(node.right, c);
        else {
            node.data = c;
            size--;
        }
        return node;
    }

    public Complaint search(int complaintId) {
        Node n = search(root, complaintId);
        return n != null ? n.data : null;
    }

    private Node search(Node node, int id) {
        if (node == null) return null;
        if (id == node.data.complaintId) return node;
        if (id < node.data.complaintId) return search(node.left, id);
        return search(node.right, id);
    }

    public boolean updateStatus(int id, String status) {
        Node n = search(root, id);
        if (n == null) return false;
        n.data.status = status;
        return true;
    }

    /** In-order traversal = chronological by complaintId */
    public List<Complaint> inOrderTraversal() {
        List<Complaint> result = new ArrayList<>();
        inOrder(root, result);
        return result;
    }

    private void inOrder(Node node, List<Complaint> list) {
        if (node == null) return;
        inOrder(node.left, list);
        list.add(node.data);
        inOrder(node.right, list);
    }

    /** Range search: complaints with id in [low, high] */
    public List<Complaint> rangeSearch(int low, int high) {
        List<Complaint> result = new ArrayList<>();
        rangeSearch(root, low, high, result);
        return result;
    }

    private void rangeSearch(Node node, int low, int high, List<Complaint> result) {
        if (node == null) return;
        if (node.data.complaintId > low)
            rangeSearch(node.left, low, high, result);
        if (node.data.complaintId >= low && node.data.complaintId <= high)
            result.add(node.data);
        if (node.data.complaintId < high)
            rangeSearch(node.right, low, high, result);
    }

    public int size() { return size; }
}
