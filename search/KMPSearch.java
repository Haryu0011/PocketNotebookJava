package gradle_noteapp.search;

import java.util.ArrayList;
import java.util.List;

public final class KMPSearch implements SearchAlgorithm {

    @Override
    public String getName() {
        return "Knuth-Morris-Pratt (KMP)";
    }

    @Override
    public SearchResult search(String text, String pattern, boolean matchCase) {
        long start = System.nanoTime();
        String source = text == null ? "" : text;
        String query = pattern == null ? "" : pattern;
        List<Integer> matches = new ArrayList<>();
        long comparisons = 0;

        if (query.isEmpty() || query.length() > source.length()) {
            return new SearchResult(matches, System.nanoTime() - start, 0, getName());
        }

        int[] lps = buildLps(query, matchCase);
        int i = 0;
        int j = 0;

        while (i < source.length()) {
            comparisons++;
            if (NaiveSearch.sameChar(source.charAt(i), query.charAt(j), matchCase)) {
                i++;
                j++;

                if (j == query.length()) {
                    matches.add(i - j);
                    j = lps[j - 1]; // Preserve overlapping matches.
                }
            } else if (j > 0) {
                j = lps[j - 1];
            } else {
                i++;
            }
        }

        return new SearchResult(matches, System.nanoTime() - start, comparisons, getName());
    }

    private int[] buildLps(String pattern, boolean matchCase) {
        int[] lps = new int[pattern.length()];
        int length = 0;
        int i = 1;

        while (i < pattern.length()) {
            if (NaiveSearch.sameChar(pattern.charAt(i), pattern.charAt(length), matchCase)) {
                lps[i++] = ++length;
            } else if (length > 0) {
                length = lps[length - 1];
            } else {
                lps[i++] = 0;
            }
        }
        return lps;
    }
}
