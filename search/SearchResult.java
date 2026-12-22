package gradle_noteapp.search;

import java.util.List;

/**
 * Immutable result and measurements produced by a search algorithm.
 *
 * characterComparisons counts comparisons between document and pattern
 * characters. Preprocessing comparisons (such as KMP's LPS construction)
 * are not included in this metric.
 */
public record SearchResult(
        List<Integer> positions,
        long executionTimeNanos,
        long characterComparisons,
        String algorithmName) {

    public SearchResult {
        positions = List.copyOf(positions);
    }

    public int matchCount() {
        return positions.size();
    }
}
