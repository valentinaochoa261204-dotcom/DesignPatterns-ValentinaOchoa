package textformatter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;

// the editor delegates formatting to the currently selected strategy.
public class DocumentEditor {
    private TextFormatter formatter;

    // Initializes the editor with a formatting strategy.
    public DocumentEditor(TextFormatter formatter) {
        setFormatter(formatter);
    }
    // Changes the current formatting strategy and rejects null values.
    public void setFormatter(TextFormatter formatter) {
        if (formatter == null) throw new IllegalArgumentException("Formatter cannot be null");
        this.formatter = formatter;
    }
    // Returns the document formatted using the current strategy.
    public String preview(String text) {
        return formatter.format(Objects.requireNonNull(text));
    }
    // Generates the visual preview using the current formatting strategy.
    public String renderPreview(String text) {
        return formatter.renderPreview(Objects.requireNonNull(text));
    }
    // Adjusts the file name to match the selected format's extension.
    public Path outputPath(Path path) {
        String name = path.getFileName().toString();
        String extension = formatter.getExtension();
        if (name.endsWith(extension)) return path;
        int dot = name.lastIndexOf('.');
        if (dot > 0) name = name.substring(0, dot);
        return path.resolveSibling(name + extension);
    }
    // Saves the formatted document as a UTF-8 file and returns its path.
    public Path saveDocument(String text, Path path) throws IOException {
        Path output = outputPath(path);
        Files.writeString(output, preview(text), StandardCharsets.UTF_8);
        return output;
    }
}
