package gradle_noteapp.search;

import java.util.List;

public final class ReplaceEngine {
    private ReplaceEngine() {}

    public record ReplaceResult(String text, int replacements) {}

    public static ReplaceResult replaceAll(
            String text, String search, String replacement, boolean matchCase) {
        return replaceAll(text, search, replacement, matchCase, new KMPSearch());
    }

    public static ReplaceResult replaceAll(
            String text, String search, String replacement, boolean matchCase,
            SearchAlgorithm algorithm) {
        String source = text == null ? "" : text;
        String query = search == null ? "" : search;
        if (query.isEmpty()) return new ReplaceResult(source, 0);
        SearchResult searchResult = (algorithm == null ? new KMPSearch() : algorithm)
                .search(source, query, matchCase);
        return replaceAll(source, query, replacement, searchResult);
    }

    /** Reuses an existing search result so the selected algorithm runs only once. */
    public static ReplaceResult replaceAll(
            String text, String search, String replacement, SearchResult searchResult) {
        String source = text == null ? "" : text;
        String query = search == null ? "" : search;
        if (query.isEmpty() || searchResult == null || searchResult.positions().isEmpty()) {
            return new ReplaceResult(source, 0);
        }
        String insert = replacement == null ? "" : replacement;
        List<Integer> matches = searchResult.positions();

        StringBuilder output = new StringBuilder();
        int copiedThrough = 0;
        int replacements = 0;
        for (int position : matches) {
            if (position < copiedThrough) continue; // Skip overlapping replacements.
            output.append(source, copiedThrough, position);
            output.append(insert);
            copiedThrough = position + query.length();
            replacements++;
        }
        output.append(source.substring(copiedThrough));
        return new ReplaceResult(output.toString(), replacements);
    }

    public static ReplaceResult replaceFirst(
            String text, String search, String replacement, boolean matchCase) {
        return replaceFirst(text, search, replacement, matchCase, new KMPSearch());
    }

    public static ReplaceResult replaceFirst(
            String text, String search, String replacement, boolean matchCase,
            SearchAlgorithm algorithm) {
        String source = text == null ? "" : text;
        String query = search == null ? "" : search;
        if (query.isEmpty()) return new ReplaceResult(source, 0);
        SearchResult searchResult = (algorithm == null ? new KMPSearch() : algorithm)
                .search(source, query, matchCase);
        return replaceFirst(source, query, replacement, searchResult);
    }

    /** Reuses an existing search result so the selected algorithm runs only once. */
    public static ReplaceResult replaceFirst(
            String text, String search, String replacement, SearchResult searchResult) {
        String source = text == null ? "" : text;
        String query = search == null ? "" : search;
        if (query.isEmpty() || searchResult == null || searchResult.positions().isEmpty()) {
            return new ReplaceResult(source, 0);
        }
        String insert = replacement == null ? "" : replacement;
        int position = searchResult.positions().get(0);
        String updated = source.substring(0, position)
                + insert
                + source.substring(position + query.length());
        return new ReplaceResult(updated, 1);
    }
}
