package gradle_noteapp.search;

import java.util.List;

/**
 * Backward-compatible facade. Existing UI code continues to use this class;
 * until Config selection is added, KMP remains the default algorithm.
 */
public final class SearchEngine {
    private static final SearchAlgorithm DEFAULT_ALGORITHM = new KMPSearch();

    private SearchEngine() {}

    public static List<Integer> findAll(String text, String pattern, boolean matchCase) {
        return DEFAULT_ALGORITHM.search(text, pattern, matchCase).positions();
    }

    public static SearchResult search(String text, String pattern, boolean matchCase) {
        return DEFAULT_ALGORITHM.search(text, pattern, matchCase);
    }
}
