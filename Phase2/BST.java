/**
 * Generic Binary Search Tree: the BST class developed in class, with a key
 * of any type that implements Comparable. Keys are unique and are compared
 * only with compareTo (never with <, > or ==).
 *
 * n = number of keys, h = height of the tree.
 */
public class BST<K extends Comparable<K>, T> implements IBST<K, T> {

    private BSTNode<K, T> root;     // root of the tree (null if empty)
    private BSTNode<K, T> current;  // node used by retrieve()
    private int count;              // number of keys, kept up to date by insert/removeKey
    private boolean removed;        // set by remove_aux when it finds the key

    // Creates an empty tree
    public BST() {
        root = current = null;
        count = 0;
    }

    // True if the tree has no keys. O(1)
    public boolean empty() {
        return root == null;
    }

    // Number of keys, read from a field (no traversal). O(1)
    public int size() {
        return count;
    }

    // Data of the current node (valid only after a successful findKey or insert). O(1)
    public T retrieve() {
        return current.data;
    }

    /**
     * Searches for the key. If it is found, current becomes its node and true
     * is returned. If it is not found, current becomes the last node visited
     * (the node that would be the parent of the key); insert relies on this.
     * O(h)
     */
    public boolean findKey(K key) {
        BSTNode<K, T> p = root;
        BSTNode<K, T> q = root;

        if (empty())
            return false;

        while (p != null) {
            q = p;
            int cmp = key.compareTo(p.key);   // one comparison per node visited
            if (cmp == 0) {
                current = p;
                return true;
            } else if (cmp < 0)
                p = p.left;
            else
                p = p.right;
        }

        current = q;
        return false;
    }

    /**
     * Inserts the key with its data. Returns false, and changes nothing,
     * if the key already exists. On success current is the new node. O(h)
     */
    public boolean insert(K key, T data) {
        BSTNode<K, T> saved = current;

        if (findKey(key)) {
            current = saved;    // findKey moved current: put it back (no change)
            return false;
        }

        BSTNode<K, T> p = new BSTNode<K, T>(key, data);
        if (empty()) {
            root = current = p;
        } else {
            // findKey left current on the parent of the new key
            if (key.compareTo(current.key) < 0)
                current.left = p;
            else
                current.right = p;
            current = p;
        }
        count++;
        return true;
    }

    // Removes the key and its data; false if the key does not exist. O(h)
    public boolean removeKey(K key) {
        removed = false;
        root = remove_aux(key, root);
        current = root;
        if (removed)
            count--;
        return removed;
    }

    // Removes the key from the subtree p and returns the new root of that subtree
    private BSTNode<K, T> remove_aux(K key, BSTNode<K, T> p) {
        if (p == null)
            return null;                                // key not in this subtree

        int cmp = key.compareTo(p.key);
        if (cmp < 0)
            p.left = remove_aux(key, p.left);           // go left
        else if (cmp > 0)
            p.right = remove_aux(key, p.right);         // go right
        else {
            removed = true;                             // key found
            if (p.left != null && p.right != null) {
                // Two children: copy the smallest key of the right subtree
                // (the in-order successor) into p, then delete it from there.
                BSTNode<K, T> q = find_min(p.right);
                p.key = q.key;
                p.data = q.data;
                p.right = remove_aux(q.key, p.right);
            } else {
                // Zero or one child: replace p by its only child (or null)
                if (p.right == null)
                    return p.left;
                return p.right;
            }
        }
        return p;
    }

    // Leftmost (smallest-key) node of a non-empty subtree. O(h)
    private BSTNode<K, T> find_min(BSTNode<K, T> p) {
        while (p.left != null)
            p = p.left;
        return p;
    }

    // Data of all nodes in increasing order of key. O(n)
    public LinkedList<T> inOrder() {
        LinkedList<T> result = new LinkedList<T>();
        inOrder_aux(root, result);
        return result;
    }

    private void inOrder_aux(BSTNode<K, T> p, LinkedList<T> result) {
        if (p == null)
            return;
        inOrder_aux(p.left, result);
        result.insert(p.data);      // LinkedList.insert adds after the last inserted element
        inOrder_aux(p.right, result);
    }

    /**
     * Data of every node with low <= key <= high, in increasing order of key.
     * Only subtrees that can contain such keys are visited. O(h + k)
     */
    public LinkedList<T> rangeSearch(K low, K high) {
        LinkedList<T> result = new LinkedList<T>();
        rangeSearch_aux(root, low, high, result);
        return result;
    }

    private void rangeSearch_aux(BSTNode<K, T> p, K low, K high, LinkedList<T> result) {
        if (p == null)
            return;
        int cmpLow = low.compareTo(p.key);
        int cmpHigh = high.compareTo(p.key);

        if (cmpLow < 0)                          // keys smaller than p.key may be in range
            rangeSearch_aux(p.left, low, high, result);
        if (cmpLow <= 0 && cmpHigh >= 0)         // low <= p.key <= high
            result.insert(p.data);
        if (cmpHigh > 0)                         // keys larger than p.key may be in range
            rangeSearch_aux(p.right, low, high, result);
    }

    // Number of nodes on the longest root-to-leaf path (0 if empty). O(n)
    public int height() {
        return height_aux(root);
    }

    private int height_aux(BSTNode<K, T> p) {
        if (p == null)
            return 0;
        int leftHeight = height_aux(p.left);
        int rightHeight = height_aux(p.right);
        if (leftHeight > rightHeight)
            return leftHeight + 1;
        return rightHeight + 1;
    }

    /**
     * Number of nodes visited by a search for the key (one comparison per
     * node visited, 0 if the tree is empty). Uses a local pointer, so neither
     * the tree nor current changes. O(h)
     */
    public int nbKeyComp(K key) {
        BSTNode<K, T> p = root;
        int visited = 0;

        while (p != null) {
            visited++;
            int cmp = key.compareTo(p.key);
            if (cmp == 0)
                return visited;
            else if (cmp < 0)
                p = p.left;
            else
                p = p.right;
        }
        return visited;
    }
}
