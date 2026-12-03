package notifications;

import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

// Provides the basic notification functionality.
public class BasicNotifier implements Notifier {

    private final Consumer<String> output;

    // Initializes the notifier with console output.
    public BasicNotifier() {
        this(System.out::println);
    }

    // Initializes the notifier with a custom output.
    public BasicNotifier(Consumer<String> output) {
        this.output = Objects.requireNonNull(output);
    }

    // Sends the basic notification and returns the channel used.
    @Override
    public List<String> send(String message) {
        output.accept("[Basic] " + Objects.requireNonNull(message));

        return List.of("Basic");
    }
}