package gradle_noteapp.search;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Boyer-Moore search using the bad-character heuristic.
 * After a full match, shifts by one position so overlapping matches are found.
 */
public final class BoyerMooreSearch implements SearchAlgorithm {

    @Override
    public String getName() {
        return "Boyer-Moore (Bad Character)";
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

        Map<Character, Integer> lastOccurrence = new HashMap<>();
        for (int i = 0; i < query.length(); i++) {
            lastOccurrence.put(
                    NaiveSearch.normalize(query.charAt(i), matchCase), i);
        }

        int shift = 0;
        int lastStart = source.length() - query.length();

        while (shift <= lastStart) {
            int j = query.length() - 1;

            while (j >= 0) {
                comparisons++;
                char textChar = NaiveSearch.normalize(source.charAt(shift + j), matchCase);
                char patternChar = NaiveSearch.normalize(query.charAt(j), matchCase);
                if (textChar != patternChar) {
                    break;
                }
                j--;
            }

            if (j < 0) {
                matches.add(shift);
                shift++; // Ensure overlapping matches are not skipped.
            } else {
                char mismatched = NaiveSearch.normalize(source.charAt(shift + j), matchCase);
                int last = lastOccurrence.getOrDefault(mismatched, -1);
                shift += Math.max(1, j - last);
            }
        }

        return new SearchResult(matches, System.nanoTime() - start, comparisons, getName());
    }
}
