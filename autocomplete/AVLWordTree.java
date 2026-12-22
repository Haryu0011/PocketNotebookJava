package gradle_noteapp.autocomplete;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/** AVL tree keyed by normalized whole words; prefix queries use an ordered range scan. */
public final class AVLWordTree implements AutocompleteStructure {
    private static final class Node {
        final String key;
        String displayWord;
        int frequency = 1;
        int height = 1;
        Node left;
        Node right;

        Node(String key, String displayWord) {
            this.key = key;
            this.displayWord = displayWord;
        }
    }

    private Node root;
    private int nodeCount;
    private long characterComparisons;
    private long nodeVisits;

    @Override
    public void insert(String word) {
        if (word == null || word.isEmpty()) return;
        root = insert(root, AutocompleteSupport.normalize(word), word);
    }

    private Node insert(Node node, String key, String displayWord) {
        if (node == null) {
            nodeCount++;
            return new Node(key, displayWord);
        }

        int comparison = compareWords(key, node.key);
        if (comparison < 0) {
            node.left = insert(node.left, key, displayWord);
        } else if (comparison > 0) {
            node.right = insert(node.right, key, displayWord);
        } else {
            node.frequency++;
            return node;
        }

        updateHeight(node);
        return rebalance(node);
    }

    @Override
    public List<AutocompleteSuggestion> suggest(String prefix, int limit) {
        List<AutocompleteSuggestion> results = new ArrayList<>();
        if (prefix == null || prefix.isEmpty() || limit <= 0) return results;
        String normalized = AutocompleteSupport.normalize(prefix);

        // Locate the first key that is lexicographically >= the prefix.
        Deque<Node> stack = new ArrayDeque<>();
        Node current = root;
        while (current != null) {
            nodeVisits++;
            int comparison = compareWords(current.key, normalized);
            if (comparison >= 0) {
                stack.push(current);
                current = current.left;
            } else {
                current = current.right;
            }
        }

        // In-order traversal from the lower bound; all matching prefixes are contiguous.
        while (!stack.isEmpty()) {
            Node node = stack.pop();
            nodeVisits++;
            if (!startsWith(node.key, normalized)) break;
            results.add(new AutocompleteSuggestion(node.displayWord, node.frequency));
            pushLeftBranch(node.right, stack);
        }

        return AutocompleteSupport.rankAndLimit(results, limit);
    }

    private void pushLeftBranch(Node node, Deque<Node> stack) {
        while (node != null) {
            nodeVisits++;
            stack.push(node);
            node = node.left;
        }
    }

    private int compareWords(String left, String right) {
        int common = Math.min(left.length(), right.length());
        for (int i = 0; i < common; i++) {
            characterComparisons++;
            int comparison = Character.compare(left.charAt(i), right.charAt(i));
            if (comparison != 0) return comparison;
        }
        return Integer.compare(left.length(), right.length());
    }

    private boolean startsWith(String word, String prefix) {
        if (word.length() < prefix.length()) return false;
        for (int i = 0; i < prefix.length(); i++) {
            characterComparisons++;
            if (word.charAt(i) != prefix.charAt(i)) return false;
        }
        return true;
    }

    private int height(Node node) { return node == null ? 0 : node.height; }

    private void updateHeight(Node node) {
        node.height = 1 + Math.max(height(node.left), height(node.right));
    }

    private int balance(Node node) { return height(node.left) - height(node.right); }

    private Node rebalance(Node node) {
        int balance = balance(node);
        if (balance > 1) {
            if (balance(node.left) < 0) node.left = rotateLeft(node.left);
            return rotateRight(node);
        }
        if (balance < -1) {
            if (balance(node.right) > 0) node.right = rotateRight(node.right);
            return rotateLeft(node);
        }
        return node;
    }

    private Node rotateRight(Node top) {
        Node pivot = top.left;
        Node middle = pivot.right;
        pivot.right = top;
        top.left = middle;
        updateHeight(top);
        updateHeight(pivot);
        return pivot;
    }

    private Node rotateLeft(Node top) {
        Node pivot = top.right;
        Node middle = pivot.left;
        pivot.left = top;
        top.right = middle;
        updateHeight(top);
        updateHeight(pivot);
        return pivot;
    }

    @Override public String getName() { return "AVL Word Tree"; }
    @Override public int getNodeCount() { return nodeCount; }
    @Override public int getUniqueWordCount() { return nodeCount; }
    @Override public long getCharacterComparisons() { return characterComparisons; }
    @Override public long getNodeVisits() { return nodeVisits; }
    @Override public void resetQueryMetrics() {
        characterComparisons = 0;
        nodeVisits = 0;
    }
}
