package textformatter;
// Converts the document into structured HTML content.
public class HTMLFormatter implements TextFormatter {

    // Returns the original text while preserving Markdown syntax.
    @Override public String format(String text) {
        return SimpleMarkup.html(text);
    }
    // Returns the extension used for Markdown files.
    @Override public String getExtension() {
        return ".html";
    }
    // Returns the display name of the Markdown format.
    @Override public String getName() {
        return "HTML";
    }
    // Converts Markdown into HTML for the visual preview.
    @Override public String renderPreview(String text) {
        return format(text);
    }
}
