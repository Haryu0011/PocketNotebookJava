package gradle_noteapp.autocomplete;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/** Shared normalization and ranking rules, independent of the tree structure. */
final class AutocompleteSupport {
    private AutocompleteSupport() {}

    static String normalize(String word) {
        return word.toLowerCase(Locale.ROOT);
    }

    static List<AutocompleteSuggestion> rankAndLimit(
            List<AutocompleteSuggestion> suggestions, int limit) {
        if (limit <= 0 || suggestions.isEmpty()) return List.of();
        suggestions.sort(Comparator
                .comparingInt(AutocompleteSuggestion::frequency).reversed()
                .thenComparing(s -> normalize(s.word())));
        if (suggestions.size() <= limit) return suggestions;
        return new ArrayList<>(suggestions.subList(0, limit));
    }
}
