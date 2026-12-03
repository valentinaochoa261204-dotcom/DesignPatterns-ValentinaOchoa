package checks;

import textformatter.FormatterGUI;
import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

// Run manually on a desktop to check live editing and switching in the Swing UI.
public class GuiSmokeCheck {
    private static <T extends Component> List<T> find(Container root, Class<T> type) {
        List<T> result = new ArrayList<>();
        for (Component child : root.getComponents()) {
            if (type.isInstance(child)) result.add(type.cast(child));
            if (child instanceof Container container) result.addAll(find(container, type));
        }
        return result;
    }
    public static void main(String[] args) throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            FormatterGUI gui = new FormatterGUI();
            try {
                gui.setVisible(true);
                List<JTextArea> areas = find(gui, JTextArea.class);
                JTextArea input = areas.stream().filter(JTextArea::isEditable).findFirst().orElseThrow();
                JTextArea source = areas.stream().filter(a -> !a.isEditable()).findFirst().orElseThrow();
                JComboBox<?> formats = find(gui, JComboBox.class).get(0);
                input.setText("# Demo\n**bold**");
                if (!source.getText().equals("Demo\nbold")) throw new AssertionError("Plain preview");
                formats.setSelectedIndex(1);
                if (!source.getText().contains("<strong>bold</strong>")) throw new AssertionError("HTML preview");
                formats.setSelectedIndex(2);
                if (!source.getText().equals(input.getText())) throw new AssertionError("Markdown preview");
                input.setText("Changed");
                if (!source.getText().equals("Changed")) throw new AssertionError("Live update");
                System.out.println("PASS: Swing window, live editing and format switching");
            } finally { gui.dispose(); }
        });
    }
}
