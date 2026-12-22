package gradle_noteapp.autocomplete;

import java.util.List;

/** Suggestions plus build-time and prefix-query measurements. */
public record RecommendationResult(
        String structureName,
        List<AutocompleteSuggestion> suggestions,
        int documentCharacters,
        int documentTokens,
        int uniqueWords,
        int nodeCount,
        int prefixLength,
        long buildTimeNanos,
        long lookupTimeNanos,
        long buildCharacterComparisons,
        long lookupCharacterComparisons,
        long lookupNodeVisits,
        String buildComplexity,
        String lookupComplexity,
        String auxiliarySpace) {

    public RecommendationResult {
        suggestions = List.copyOf(suggestions);
    }
}
