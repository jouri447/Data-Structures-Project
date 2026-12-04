/**
 * A node of the generic BST: a key, the data stored with it,
 * and links to the left and right subtrees.
 */
public class BSTNode<K extends Comparable<K>, T> {

    public K key;
    public T data;
    public BSTNode<K, T> left, right;

    // Creates a leaf node
    public BSTNode(K key, T data) {
        this.key = key;
        this.data = data;
        left = right = null;
    }

    // Creates a node with the given subtrees
    public BSTNode(K key, T data, BSTNode<K, T> left, BSTNode<K, T> right) {
        this.key = key;
        this.data = data;
        this.left = left;
        this.right = right;
    }
}
