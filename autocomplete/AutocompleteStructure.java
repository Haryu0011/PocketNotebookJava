package gradle_noteapp.autocomplete;

import java.util.List;

/** Common contract for the data structures used by document autocomplete. */
public interface AutocompleteStructure {
    void insert(String word);

    List<AutocompleteSuggestion> suggest(String prefix, int limit);

    String getName();

    int getNodeCount();

    int getUniqueWordCount();

    long getCharacterComparisons();

    long getNodeVisits();

    void resetQueryMetrics();
}
