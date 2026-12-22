package gradle_noteapp.ui;

public final class Statistics {
    private Statistics() {}

    /**
     * Counts whitespace-separated words. Consecutive spaces, tabs and newlines
     * are treated as a single separator. Punctuation remains part of a word.
     */
    public static int countWords(String text) {
        if (text == null || text.isBlank()) {
            return 0;
        }

        String trimmed = text.trim();
        return trimmed.isEmpty() ? 0 : trimmed.split("\\s+").length;
    }
}
