package textformatter;

public class MarkdownFormatter implements TextFormatter {
    @Override public String format(String text) {
        return text;
    }
    @Override public String getExtension() {
        return ".md";
    }
    @Override public String getName() {
        return "Markdown";
    }
    @Override public String renderPreview(String text) {
        return SimpleMarkup.html(text);
    }
}
