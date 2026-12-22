package gradle_noteapp.io;

import javax.swing.JFileChooser;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public final class FileManager {
    private FileManager() {}

    public static JFileChooser createTextFileChooser() {
        JFileChooser chooser = new JFileChooser();
        chooser.setAcceptAllFileFilterUsed(false);
        chooser.setFileFilter(new FileNameExtensionFilter("Text files (*.txt)", "txt"));
        return chooser;
    }

    public static String read(Path path) throws IOException {
        return Files.readString(path, StandardCharsets.UTF_8);
    }

    public static void write(Path path, String content) throws IOException {
        Files.writeString(path, content, StandardCharsets.UTF_8);
    }

    public static boolean hasTxtExtension(Path path) {
        String name = path.getFileName().toString().toLowerCase();
        return name.endsWith(".txt");
    }

    public static Path ensureTxtExtension(Path path) {
        return hasTxtExtension(path) ? path : path.resolveSibling(path.getFileName() + ".txt");
    }
}
