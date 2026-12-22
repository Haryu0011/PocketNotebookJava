package gradle_noteapp.search;

import java.util.ArrayList;
import java.util.List;

public final class NaiveSearch implements SearchAlgorithm {

    @Override
    public String getName() {
        return "Naive Search";
    }

    @Override
    public SearchResult search(String text, String pattern, boolean matchCase) {
        long start = System.nanoTime();
        String source = text == null ? "" : text;
        String query = pattern == null ? "" : pattern;
        List<Integer> matches = new ArrayList<>();
        long comparisons = 0;

        if (!query.isEmpty() && query.length() <= source.length()) {
            for (int startAt = 0; startAt <= source.length() - query.length(); startAt++) {
                int j = 0;
                while (j < query.length()) {
                    comparisons++;
                    if (!sameChar(source.charAt(startAt + j), query.charAt(j), matchCase)) {
                        break;
                    }
                    j++;
                }
                if (j == query.length()) {
                    matches.add(startAt);
                }
            }
        }

        return new SearchResult(matches, System.nanoTime() - start, comparisons, getName());
    }

    static boolean sameChar(char a, char b, boolean matchCase) {
        return matchCase ? a == b
                : Character.toLowerCase(a) == Character.toLowerCase(b);
    }

    static char normalize(char value, boolean matchCase) {
        return matchCase ? value : Character.toLowerCase(value);
    }
}
