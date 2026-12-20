package com.binasapa.app.struktur;

import com.binasapa.app.model.Klien;

public class CustomBST {
    public static class NodeBST {
        public Klien data;
        public NodeBST left;
        public NodeBST right;

        public NodeBST(Klien data) {
            this.data = data;
            this.left = null;
            this.right = null;
        }
    }

    private NodeBST root;

    public CustomBST() {
        this.root = null;
    }

    public void insert(Klien klien) {
        if (klien == null || klien.getKodeKlien() == null || klien.getKodeKlien().trim().isEmpty()) {
            return;
        }
        root = insertRekursif(root, klien);
    }

    private NodeBST insertRekursif(NodeBST node, Klien klien) {
        if (node == null) {
            return new NodeBST(klien);
        }
        int cmp = klien.getKodeKlien().compareToIgnoreCase(node.data.getKodeKlien());
        if (cmp < 0) {
            node.left = insertRekursif(node.left, klien);
        } else if (cmp > 0) {
            node.right = insertRekursif(node.right, klien);
        } else {
            node.data = klien;
        }
        return node;
    }

    public Klien search(String kodeKlien) {
        if (kodeKlien == null || kodeKlien.trim().isEmpty()) {
            return null;
        }
        NodeBST curr = root;
        while (curr != null) {
            int cmp = kodeKlien.compareToIgnoreCase(curr.data.getKodeKlien());
            if (cmp == 0) {
                return curr.data;
            } else if (cmp < 0) {
                curr = curr.left;
            } else {
                curr = curr.right;
            }
        }
        return null;
    }

    public boolean delete(String kodeKlien) {
        if (root == null || kodeKlien == null || kodeKlien.trim().isEmpty()) {
            return false;
        }
        if (search(kodeKlien) == null) {
            return false;
        }
        root = deleteRekursif(root, kodeKlien);
        return true;
    }

    private NodeBST deleteRekursif(NodeBST node, String kodeKlien) {
        if (node == null) {
            return null;
        }
        int cmp = kodeKlien.compareToIgnoreCase(node.data.getKodeKlien());
        if (cmp < 0) {
            node.left = deleteRekursif(node.left, kodeKlien);
        } else if (cmp > 0) {
            node.right = deleteRekursif(node.right, kodeKlien);
        } else {
            if (node.left == null && node.right == null) {
                return null;
            }
            if (node.left == null) {
                return node.right;
            }
            if (node.right == null) {
                return node.left;
            }
            NodeBST successor = findMinNode(node.right);
            node.data = successor.data;
            node.right = deleteRekursif(node.right, successor.data.getKodeKlien());
        }
        return node;
    }

    public void inorder() {
        if (root == null) {
            System.out.println("Data klien di BST masih kosong.");
            return;
        }
        inorderRekursif(root);
    }

    private void inorderRekursif(NodeBST node) {
        if (node == null) {
            return;
        }
        inorderRekursif(node.left);
        System.out.println(node.data);
        inorderRekursif(node.right);
    }

    public void preorder() {
        if (root == null) {
            System.out.println("Data klien di BST masih kosong.");
            return;
        }
        preorderRekursif(root);
    }

    private void preorderRekursif(NodeBST node) {
        if (node == null) {
            return;
        }
        System.out.println(node.data);
        preorderRekursif(node.left);
        preorderRekursif(node.right);
    }

    public void postorder() {
        if (root == null) {
            System.out.println("Data klien di BST masih kosong.");
            return;
        }
        postorderRekursif(root);
    }

    private void postorderRekursif(NodeBST node) {
        if (node == null) {
            return;
        }
        postorderRekursif(node.left);
        postorderRekursif(node.right);
        System.out.println(node.data);
    }

    public Klien findMin() {
        if (root == null) {
            return null;
        }
        return findMinNode(root).data;
    }

    private NodeBST findMinNode(NodeBST node) {
        NodeBST curr = node;
        while (curr.left != null) {
            curr = curr.left;
        }
        return curr;
    }

    public Klien findMax() {
        if (root == null) {
            return null;
        }
        NodeBST curr = root;
        while (curr.right != null) {
            curr = curr.right;
        }
        return curr.data;
    }

    public NodeBST getRoot() {
        return root;
    }

    public boolean isEmpty() {
        return root == null;
    }

    public void clear() {
        root = null;
    }
}