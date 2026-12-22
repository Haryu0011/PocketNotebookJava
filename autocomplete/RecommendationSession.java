package gradle_noteapp.autocomplete;

import java.util.List;

/** One built document index; a prefix query can be run against it repeatedly. */
public final class RecommendationSession {
    private final AutocompleteStructure structure;
    private final int documentCharacters;
    private final int documentTokens;
    private final long buildTimeNanos;
    private final long buildCharacterComparisons;
    private final String buildComplexity;
    private final String lookupComplexity;
    private final String auxiliarySpace;

    RecommendationSession(AutocompleteStructure structure, int documentCharacters,
                          int documentTokens, long buildTimeNanos,
                          long buildCharacterComparisons, String buildComplexity,
                          String lookupComplexity, String auxiliarySpace) {
        this.structure = structure;
        this.documentCharacters = documentCharacters;
        this.documentTokens = documentTokens;
        this.buildTimeNanos = buildTimeNanos;
        this.buildCharacterComparisons = buildCharacterComparisons;
        this.buildComplexity = buildComplexity;
        this.lookupComplexity = lookupComplexity;
        this.auxiliarySpace = auxiliarySpace;
    }

    public RecommendationResult recommend(String prefix, int limit) {
        structure.resetQueryMetrics();
        long start = System.nanoTime();
        List<AutocompleteSuggestion> suggestions = structure.suggest(prefix, limit);
        long lookupTime = System.nanoTime() - start;

        return new RecommendationResult(
                structure.getName(), suggestions, documentCharacters,
                documentTokens, structure.getUniqueWordCount(),
                structure.getNodeCount(), prefix == null ? 0 : prefix.length(),
                buildTimeNanos, lookupTime, buildCharacterComparisons,
                structure.getCharacterComparisons(), structure.getNodeVisits(),
                buildComplexity, lookupComplexity, auxiliarySpace);
    }
}
