package gradle_noteapp.autocomplete;

import java.util.ArrayList;
import java.util.List;

/** Ternary Search Tree (TST): lower, equal, and higher character links. */
public final class TernarySearchTree implements AutocompleteStructure {
    private static final class Node {
        final char character;
        Node left;
        Node middle;
        Node right;
        String displayWord;
        int frequency;

        Node(char character) { this.character = character; }
    }

    private Node root;
    private int nodeCount;
    private int uniqueWordCount;
    private long characterComparisons;
    private long nodeVisits;

    @Override
    public void insert(String word) {
        if (word == null || word.isEmpty()) return;
        String normalized = AutocompleteSupport.normalize(word);
        root = insert(root, normalized, word, 0);
    }

    private Node insert(Node node, String key, String displayWord, int depth) {
        char current = key.charAt(depth);
        if (node == null) {
            node = new Node(current);
            nodeCount++;
        }

        characterComparisons++;
        int comparison = Character.compare(current, node.character);
        if (comparison < 0) {
            node.left = insert(node.left, key, displayWord, depth);
        } else if (comparison > 0) {
            node.right = insert(node.right, key, displayWord, depth);
        } else if (depth + 1 < key.length()) {
            node.middle = insert(node.middle, key, displayWord, depth + 1);
        } else {
            if (node.frequency == 0) {
                node.displayWord = displayWord;
                uniqueWordCount++;
            }
            node.frequency++;
        }
        return node;
    }

    @Override
    public List<AutocompleteSuggestion> suggest(String prefix, int limit) {
        List<AutocompleteSuggestion> results = new ArrayList<>();
        if (prefix == null || prefix.isEmpty() || limit <= 0) return results;

        String normalized = AutocompleteSupport.normalize(prefix);
        Node node = findPrefixNode(normalized);
        if (node == null) return results;

        nodeVisits++; // The matched prefix node is also inspected for a terminal word.
        if (node.frequency > 0) {
            results.add(new AutocompleteSuggestion(node.displayWord, node.frequency));
        }
        collect(node.middle, results);
        return AutocompleteSupport.rankAndLimit(results, limit);
    }

    private Node findPrefixNode(String prefix) {
        Node node = root;
        int depth = 0;
        while (node != null) {
            nodeVisits++;
            characterComparisons++;
            int comparison = Character.compare(prefix.charAt(depth), node.character);
            if (comparison < 0) {
                node = node.left;
            } else if (comparison > 0) {
                node = node.right;
            } else if (++depth == prefix.length()) {
                return node;
            } else {
                node = node.middle;
            }
        }
        return null;
    }

    private void collect(Node node, List<AutocompleteSuggestion> results) {
        if (node == null) return;
        nodeVisits++;
        collect(node.left, results);
        nodeVisits++; // The matched prefix node is also inspected for a terminal word.
        if (node.frequency > 0) {
            results.add(new AutocompleteSuggestion(node.displayWord, node.frequency));
        }
        collect(node.middle, results);
        collect(node.right, results);
    }

    @Override public String getName() { return "Ternary Search Tree"; }
    @Override public int getNodeCount() { return nodeCount; }
    @Override public int getUniqueWordCount() { return uniqueWordCount; }
    @Override public long getCharacterComparisons() { return characterComparisons; }
    @Override public long getNodeVisits() { return nodeVisits; }
    @Override public void resetQueryMetrics() {
        characterComparisons = 0;
        nodeVisits = 0;
    }
}
