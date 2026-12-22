package gradle_noteapp.autocomplete;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.Comparator;

/** Trie implementation. TreeMap keeps each node's outgoing edges ordered. */
public final class Trie implements AutocompleteStructure {
    private int nodeCount; // Counts character nodes; the sentinel root is excluded.
    private int uniqueWordCount;
    private long characterComparisons;
    private long nodeVisits;

    private final Comparator<Character> childComparator = (left, right) -> {
        characterComparisons++;
        return Character.compare(left, right);
    };

    private final class Node {
        final Map<Character, Node> children = new TreeMap<>(childComparator);
        String displayWord;
        int frequency;
    }

    private final Node root = new Node();

    @Override
    public void insert(String word) {
        if (word == null || word.isEmpty()) return;
        String normalized = AutocompleteSupport.normalize(word);
        Node node = root;
        for (int i = 0; i < normalized.length(); i++) {
            char key = normalized.charAt(i);
            Node next = node.children.get(key);
            if (next == null) {
                next = new Node();
                node.children.put(key, next);
                nodeCount++;
            }
            node = next;
        }
        if (node.frequency == 0) {
            node.displayWord = word;
            uniqueWordCount++;
        }
        node.frequency++;
    }

    @Override
    public List<AutocompleteSuggestion> suggest(String prefix, int limit) {
        List<AutocompleteSuggestion> results = new ArrayList<>();
        if (prefix == null || prefix.isEmpty() || limit <= 0) return results;

        Node node = root;
        String normalized = AutocompleteSupport.normalize(prefix);
        for (int i = 0; i < normalized.length(); i++) {
            nodeVisits++;
            node = node.children.get(normalized.charAt(i));
            if (node == null) return results;
        }
        collect(node, results);
        return AutocompleteSupport.rankAndLimit(results, limit);
    }

    private void collect(Node node, List<AutocompleteSuggestion> results) {
        nodeVisits++;
        if (node.frequency > 0) {
            results.add(new AutocompleteSuggestion(node.displayWord, node.frequency));
        }
        for (Node child : node.children.values()) collect(child, results);
    }

    @Override public String getName() { return "Trie (TreeMap children)"; }
    @Override public int getNodeCount() { return nodeCount; }
    @Override public int getUniqueWordCount() { return uniqueWordCount; }
    @Override public long getCharacterComparisons() { return characterComparisons; }
    @Override public long getNodeVisits() { return nodeVisits; }
    @Override public void resetQueryMetrics() {
        characterComparisons = 0;
        nodeVisits = 0;
    }
}
