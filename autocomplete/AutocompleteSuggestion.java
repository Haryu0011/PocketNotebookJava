package gradle_noteapp.autocomplete;

/** One document word and its occurrence frequency. */
public record AutocompleteSuggestion(String word, int frequency) {}
