package gradle_noteapp.autocomplete;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Creates a selected autocomplete index from the current document. */
public final class RecommendationEngine {
    private static final Pattern WORD_PATTERN =
            Pattern.compile("[\\p{L}\\p{N}_]+(?:['’-][\\p{L}\\p{N}_]+)*");

    private RecommendationEngine() {}

    public static RecommendationSession buildIndex(String document, String structureId) {
        String source = document == null ? "" : document;
        long start = System.nanoTime();
        AutocompleteStructure structure = createStructure(structureId);
        Matcher matcher = WORD_PATTERN.matcher(source);
        int tokenCount = 0;

        while (matcher.find()) {
            structure.insert(matcher.group());
            tokenCount++;
        }
        long buildTime = System.nanoTime() - start;
        long buildComparisons = structure.getCharacterComparisons();

        String id = normalizeId(structureId);
        return new RecommendationSession(
                structure, source.length(), tokenCount, buildTime,
                buildComparisons, buildComplexity(id), lookupComplexity(id),
                auxiliarySpace(id));
    }

    public static AutocompleteStructure createStructure(String structureId) {
        return switch (normalizeId(structureId)) {
            case "tst" -> new TernarySearchTree();
            case "avl" -> new AVLWordTree();
            default -> new Trie();
        };
    }

    public static String normalizeId(String id) {
        if (id == null) return "trie";
        return switch (id) {
            case "trie", "tst", "avl" -> id;
            default -> "trie";
        };
    }

    public static String buildComplexity(String id) {
        return switch (normalizeId(id)) {
            case "tst" -> "Avg O(C log sigma); worst O(C × N)";
            case "avl" -> "O(C log V)";
            default -> "O(C log sigma)";
        };
    }

    public static String lookupComplexity(String id) {
        return switch (normalizeId(id)) {
            case "tst" -> "Avg O(P log sigma + R); worst O(N)";
            case "avl" -> "O(P log V + K × P)";
            default -> "O(P log sigma + R)";
        };
    }

    public static String auxiliarySpace(String id) {
        return switch (normalizeId(id)) {
            case "avl" -> "O(V) nodes + word keys";
            default -> "O(C) character nodes";
        };
    }
}
