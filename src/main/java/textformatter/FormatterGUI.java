package textformatter;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

// Creates the user interface for the Text Formatter.
public class FormatterGUI extends JFrame {

    private final TextFormatter[] strategies = {
            new PlainTextFormatter(),
            new HTMLFormatter(),
            new MarkdownFormatter()
    };

    private final DocumentEditor editor =
            new DocumentEditor(strategies[0]);

    private final JTextArea input = new JTextArea(
            "# My Document\n\n"
                    + "This is **bold** and *italic*.\n\n"
                    + "- First item\n- Second item"
    );

    private final JTextArea source = new JTextArea();
    private final JEditorPane rendered = new JEditorPane("text/html", "");
    private final JLabel status = new JLabel("Ready");

    // Initializes the main window and its components.
    public FormatterGUI() {

        super("Text Formatter | Strategy Pattern");

        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(940, 600);
        setLocationRelativeTo(null);

        createToolbar();
        createEditor();
        addDocumentListener();

        refreshPreview();
    }

    // Creates the formatting menu and toolbar buttons.
    private void createToolbar() {

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT));

        JComboBox<String> formats = new JComboBox<>();

        // Adds the available formatting strategies to the menu.
        for (TextFormatter strategy : strategies) {
            formats.addItem(strategy.getName());
        }

        // Changes the formatting strategy when a format is selected.
        formats.addActionListener(e -> {
            int index = formats.getSelectedIndex();

            editor.setFormatter(strategies[index]);
            refreshPreview();
        });

        JButton bold = new JButton("Bold");
        JButton italic = new JButton("Italic");
        JButton clear = new JButton("New");
        JButton save = new JButton("Save as...");

        // Assigns an action to each button.
        bold.addActionListener(e -> wrap("**", "**", "bold text"));
        italic.addActionListener(e -> wrap("*", "*", "italic text"));
        clear.addActionListener(e -> clearDocument());
        save.addActionListener(e -> save());

        // Adds the components to the toolbar.
        toolbar.add(new JLabel("Format:"));
        toolbar.add(formats);
        toolbar.add(bold);
        toolbar.add(italic);
        toolbar.add(clear);
        toolbar.add(save);

        add(toolbar, BorderLayout.NORTH);
    }

    // Creates the document input and preview areas.
    private void createEditor() {

        input.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 15));
        input.setLineWrap(true);
        input.setWrapStyleWord(true);

        source.setFont(input.getFont());

        // Prevents the user from editing the preview areas.
        source.setEditable(false);
        rendered.setEditable(false);

        // Creates the panel where the user enters text.
        JPanel left = new JPanel(new BorderLayout());

        left.setBorder(
                BorderFactory.createTitledBorder(
                        "Document (simple Markdown input)"
                )
        );

        left.add(new JScrollPane(input));

        // Creates separate tabs for the preview and exported code.
        JTabbedPane tabs = new JTabbedPane();

        tabs.addTab("Rendered preview", new JScrollPane(rendered));
        tabs.addTab("Export source", new JScrollPane(source));

        // Divides the window into two sections.
        JSplitPane split = new JSplitPane(
                JSplitPane.HORIZONTAL_SPLIT, left, tabs
        );

        split.setResizeWeight(0.5);

        add(split, BorderLayout.CENTER);

        // Adds the status message at the bottom of the window.
        status.setBorder(
                BorderFactory.createEmptyBorder(6, 10, 6, 10)
        );

        add(status, BorderLayout.SOUTH);
    }

    // Updates the preview whenever the document changes.
    private void addDocumentListener() {

        input.getDocument().addDocumentListener(new DocumentListener() {

            // Updates the preview when text is added.
            @Override
            public void insertUpdate(DocumentEvent e) {
                refreshPreview();
            }

            // Updates the preview when text is removed.
            @Override
            public void removeUpdate(DocumentEvent e) {
                refreshPreview();
            }

            // Updates the preview when document attributes change.
            @Override
            public void changedUpdate(DocumentEvent e) {
                refreshPreview();
            }
        });
    }

    // Applies bold or italic formatting to the selected text.
    private void wrap(String start, String end, String example) {

        String selected = input.getSelectedText();

        // Uses example text if nothing is selected.
        if (selected == null) {
            selected = example;
        }

        String formattedText = start + selected + end;

        input.replaceSelection(formattedText);
        input.requestFocusInWindow();
    }

    // Clears the current document after asking for confirmation.
    private void clearDocument() {

        if (input.getText().isEmpty()) {
            return;
        }

        int answer = JOptionPane.showConfirmDialog(
                this,
                "Clear the current document?",
                "New document",
                JOptionPane.YES_NO_OPTION
        );

        if (answer == JOptionPane.YES_OPTION) {
            input.setText("");
        }
    }

    // Updates the preview using the selected formatting strategy.
    private void refreshPreview() {

        String text = input.getText();

        String formattedText = editor.preview(text);
        String preview = editor.renderPreview(text);

        source.setText(formattedText);
        rendered.setText(preview);

        // Moves both previews back to the beginning.
        rendered.setCaretPosition(0);
        source.setCaretPosition(0);

        status.setText(
                "Preview updated | " + text.length() + " characters"
        );
    }

    // Saves the document using the selected formatting style.
    private void save() {

        JFileChooser chooser = new JFileChooser();

        // Sets the default file name and extension.
        Path defaultPath = editor.outputPath(Path.of("document"));
        chooser.setSelectedFile(defaultPath.toFile());

        int option = chooser.showSaveDialog(this);

        // Stops the operation if the user cancels.
        if (option != JFileChooser.APPROVE_OPTION) {
            return;
        }

        Path selectedPath = chooser.getSelectedFile().toPath();
        Path path = editor.outputPath(selectedPath);

        // Asks for confirmation if the file already exists.
        if (Files.exists(path)) {

            int answer = JOptionPane.showConfirmDialog(
                    this,
                    "Replace " + path.getFileName() + "?",
                    "Confirm overwrite",
                    JOptionPane.YES_NO_OPTION
            );

            if (answer != JOptionPane.YES_OPTION) {
                return;
            }
        }

        // Attempts to save the document.
        try {

            Path savedFile = editor.saveDocument(input.getText(), path);

            status.setText("Saved: " + savedFile);

        } catch (IOException ex) {

            // Displays an error if the document cannot be saved.
            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "Save error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}
