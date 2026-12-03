package textformatter;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

// Converts simple markup into plain text or HTML.
// Supports headings, bold text, italic text, and bullet lists.
final class SimpleMarkup {

    // Patterns used to identify the different formatting styles.
    private static final Pattern INLINE =
            Pattern.compile("\\*\\*([^*\\n]+)\\*\\*|\\*([^*\\n]+)\\*");

    private static final Pattern HEADING =
            Pattern.compile("^(#{1,6})[ \\t]+(.*)$");

    private static final Pattern BULLET =
            Pattern.compile("^[-*][ \\t]+(.*)$");

    // Prevents objects of this utility class from being created.
    private SimpleMarkup() {
    }

    // Replaces special characters so they can be displayed in HTML.
    static String escape(String text) {
        text = text.replace("&", "&amp;");
        text = text.replace("<", "&lt;");
        text = text.replace(">", "&gt;");
        text = text.replace("\"", "&quot;");

        return text;
    }

    // Converts or removes bold and italic formatting.
    private static String inline(String text, boolean html) {

        if (html) {
            text = escape(text);
        }

        Matcher matcher = INLINE.matcher(text);
        StringBuilder result = new StringBuilder();

        int start = 0;

        while (matcher.find()) {

            // Adds the text before the formatting symbols.
            result.append(text.substring(start, matcher.start()));

            // Checks if the text is bold.
            if (matcher.group(1) != null) {

                String content = matcher.group(1);

                if (html) {
                    result.append("<strong>" + content + "</strong>");
                } else {
                    result.append(content);
                }

            } else {

                // Handles italic text.
                String content = matcher.group(2);

                if (html) {
                    result.append("<em>" + content + "</em>");
                } else {
                    result.append(content);
                }
            }

            start = matcher.end();
        }

        // Adds any remaining text.
        result.append(text.substring(start));

        return result.toString();
    }

    // Removes formatting symbols to create plain text.
    static String plain(String text) {

        String[] lines = text.split("\\R", -1);

        for (int i = 0; i < lines.length; i++) {

            Matcher heading = HEADING.matcher(lines[i]);
            Matcher bullet = BULLET.matcher(lines[i]);

            // Removes the hashtag symbols from headings.
            if (heading.matches()) {
                lines[i] = heading.group(2);
            }

            // Keeps a simple dash for bullet lists.
            else if (bullet.matches()) {
                lines[i] = "- " + bullet.group(1);
            }

            // Removes bold and italic formatting.
            lines[i] = inline(lines[i], false);
        }

        return String.join("\n", lines);
    }

    // Converts the document into HTML format.
    static String html(String text) {

        StringBuilder result = new StringBuilder();

        // Creates the basic HTML structure.
        result.append("<!DOCTYPE html>\n");
        result.append("<html>\n");
        result.append("<head><meta charset=\"UTF-8\"></head>\n");
        result.append("<body>\n");

        String[] lines = text.split("\\R", -1);

        boolean inList = false;

        for (String line : lines) {

            Matcher bullet = BULLET.matcher(line);
            Matcher heading = HEADING.matcher(line);

            // Checks if the current line is a bullet point.
            if (bullet.matches()) {

                if (!inList) {
                    result.append("<ul>\n");
                    inList = true;
                }

                String content = inline(bullet.group(1), true);

                result.append("<li>" + content + "</li>\n");

            } else {

                // Closes the list when there are no more bullet points.
                if (inList) {
                    result.append("</ul>\n");
                    inList = false;
                }

                // Converts headings into HTML heading tags.
                if (heading.matches()) {

                    int level = heading.group(1).length();
                    String content = inline(heading.group(2), true);

                    result.append("<h" + level + ">");
                    result.append(content);
                    result.append("</h" + level + ">\n");

                }

                // Converts regular text into HTML paragraphs.
                else if (!line.isBlank()) {

                    String content = inline(line, true);

                    result.append("<p>" + content + "</p>\n");
                }
            }
        }

        // Closes the list if the document ends with a bullet point.
        if (inList) {
            result.append("</ul>\n");
        }

        // Closes the HTML document.
        result.append("</body>\n");
        result.append("</html>");

        return result.toString();
    }
}