package textformatter;
// Converts formatted documents into plain text.
public class PlainTextFormatter implements TextFormatter {

    // Removes formatting symbols and returns the plain text.
    @Override public String format(String text) {
        return SimpleMarkup.plain(text);
    }
    // Returns the extension used for plain text files.
    @Override public String getExtension() {
        return ".txt";
    }
    // Returns the display name of the plain text format.
    @Override public String getName() {
        return "Plain Text";
    }
}
