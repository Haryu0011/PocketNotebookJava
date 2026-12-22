package gradle_noteapp.search;

public interface SearchAlgorithm {
    SearchResult search(String text, String pattern, boolean matchCase);

    String getName();
}
