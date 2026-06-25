package civiceye.util;

import civiceye.model.Incident;

/**
 * AVL Tree — CO1
 * Self-balancing BST for O(log n) insert, search, delete of Incident records.
 */
public class AVLTree {

    private static class Node {
        Incident data;
        Node left, right;
        int height;

        Node(Incident data) {
            this.data = data;
            height = 1;
        }
    }

    private Node root;
    private int size;

    private int height(Node n) {
        return n == null ? 0 : n.height;
    }

    private int balanceFactor(Node n) {
        return n == null ? 0 : height(n.left) - height(n.right);
    }

    private void updateHeight(Node n) {
        n.height = 1 + Math.max(height(n.left), height(n.right));
    }

    private Node rotateRight(Node y) {
        Node x = y.left;
        Node T2 = x.right;
        x.right = y;
        y.left = T2;
        updateHeight(y);
        updateHeight(x);
        return x;
    }

    private Node rotateLeft(Node x) {
        Node y = x.right;
        Node T2 = y.left;
        y.left = x;
        x.right = T2;
        updateHeight(x);
        updateHeight(y);
        return y;
    }

    private Node balance(Node n) {
        updateHeight(n);
        int bf = balanceFactor(n);

        // Left Heavy
        if (bf > 1) {
            if (balanceFactor(n.left) < 0)
                n.left = rotateLeft(n.left);   // LR
            return rotateRight(n);
        }
        // Right Heavy
        if (bf < -1) {
            if (balanceFactor(n.right) > 0)
                n.right = rotateRight(n.right); // RL
            return rotateLeft(n);
        }
        return n;
    }

    public void insert(Incident incident) {
        root = insert(root, incident);
        size++;
    }

    private Node insert(Node node, Incident incident) {
        if (node == null) return new Node(incident);
        if (incident.id < node.data.id)
            node.left = insert(node.left, incident);
        else if (incident.id > node.data.id)
            node.right = insert(node.right, incident);
        else {
            node.data = incident; // update existing
            size--;               // counter-acted by outer increment
        }
        return balance(node);
    }

    public Incident search(int id) {
        Node result = search(root, id);
        return result != null ? result.data : null;
    }

    private Node search(Node node, int id) {
        if (node == null) return null;
        if (id == node.data.id) return node;
        if (id < node.data.id) return search(node.left, id);
        return search(node.right, id);
    }

    public boolean delete(int id) {
        boolean[] deleted = {false};
        root = delete(root, id, deleted);
        if (deleted[0]) size--;
        return deleted[0];
    }

    private Node delete(Node node, int id, boolean[] deleted) {
        if (node == null) return null;
        if (id < node.data.id)
            node.left = delete(node.left, id, deleted);
        else if (id > node.data.id)
            node.right = delete(node.right, id, deleted);
        else {
            deleted[0] = true;
            if (node.left == null || node.right == null)
                return node.left != null ? node.left : node.right;
            // In-order successor
            Node successor = node.right;
            while (successor.left != null) successor = successor.left;
            node.data = successor.data;
            node.right = delete(node.right, successor.data.id, new boolean[]{false});
        }
        return balance(node);
    }

    /** In-order traversal — sorted output */
    public void inOrder() {
        System.out.println("  [AVL Tree In-Order]:");
        inOrder(root);
        System.out.println();
    }

    private void inOrder(Node node) {
        if (node == null) return;
        inOrder(node.left);
        System.out.println("    " + node.data);
        inOrder(node.right);
    }

    public int size() { return size; }
    public boolean isEmpty() { return root == null; }
}
