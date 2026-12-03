package textformatter;

// Strategy: every format defines its own export and visual preview.
public interface TextFormatter {
    String format(String text); // It formats the text to the selected formatting style.
    String getExtension(); 	// It returns the file extension for the selected format.
    String getName(); // Returns the name of the formatting style

    // Generates a default HTML preview and keeps text spacing
    default String renderPreview(String text) {
        return "<html><body><pre>" + SimpleMarkup.escape(format(text)) + "</pre></body></html>";
    }
}
