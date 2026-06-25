package jobmatch;

public class BST {
    class Node {
        Candidate data;
        Node left, right;
        Node(Candidate data) { this.data = data; }
    }

    Node root;

    public void insert(Candidate c) {
        root = insertRec(root, c);
    }

    private Node insertRec(Node root, Candidate c) {
        if (root == null) return new Node(c);
        if (c.id < root.data.id) root.left = insertRec(root.left, c);
        else if (c.id > root.data.id) root.right = insertRec(root.right, c);
        else System.out.println("Candidate ID already exists.");
        return root;
    }

    public Candidate search(int id) {
        Node result = searchRec(root, id);
        return result == null ? null : result.data;
    }

    private Node searchRec(Node root, int id) {
        if (root == null || root.data.id == id) return root;
        if (id < root.data.id) return searchRec(root.left, id);
        return searchRec(root.right, id);
    }

    public void inorder() {
        if (root == null) {
            System.out.println("No candidates found.");
            return;
        }
        inorderRec(root);
    }

    private void inorderRec(Node root) {
        if (root != null) {
            inorderRec(root.left);
            System.out.println(root.data);
            inorderRec(root.right);
        }
    }
}
