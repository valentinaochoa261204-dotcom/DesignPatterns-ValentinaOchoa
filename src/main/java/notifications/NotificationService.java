package notifications;

import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Consumer;
import java.util.function.UnaryOperator;

// Manages notification preferences, available channels,
// and the history of sent notifications.
public class NotificationService {

    // Basic notifier used for every notification.
    private final Notifier basic;

    // Stores the available notification channels.
    private final Map<String, UnaryOperator<Notifier>> registry =
            new LinkedHashMap<>();

    // Stores the channels enabled by the user.
    private final Set<String> enabled = new LinkedHashSet<>();

    // Stores previously sent notifications.
    private final List<NotificationRecord> history = new ArrayList<>();

    // Initializes the notification service with console output.
    public NotificationService() {
        this(System.out::println);
    }

    // Initializes the basic notifier and registers
    // the default notification channels.
    public NotificationService(Consumer<String> output) {

        basic = new BasicNotifier(output);

        registerChannel("SMS",
                notifier -> new SMSDecorator(notifier, output));

        registerChannel("Email",
                notifier -> new EmailDecorator(notifier, output));

        registerChannel("Slack",
                notifier -> new SlackDecorator(notifier, output));
    }

    // Registers a new notification channel.
    public void registerChannel(String name,
                                UnaryOperator<Notifier> factory) {

        Objects.requireNonNull(name);
        Objects.requireNonNull(factory);

        // Prevents invalid or duplicate channels from being registered.
        if (name.isBlank() || name.equalsIgnoreCase("Basic")
                || registry.containsKey(name)) {

            throw new IllegalArgumentException(
                    "Invalid or duplicate channel: " + name
            );
        }

        registry.put(name, factory);
    }

    // Enables the notification channel selected by the user.
    public void enableChannel(String name) {

        validateChannel(name);

        enabled.add(name);
    }

    // Disables the notification channel selected by the user.
    public void disableChannel(String name) {

        validateChannel(name);

        enabled.remove(name);
    }

    // Checks if the selected notification channel exists.
    private void validateChannel(String name) {

        if (!registry.containsKey(name)) {

            throw new IllegalArgumentException(
                    "Unknown channel: " + name
            );
        }
    }

    // Returns a list of all available notification channels.
    public List<String> getAvailableChannels() {
        return List.copyOf(registry.keySet());
    }

    // Returns a list of the currently enabled channels.
    public List<String> getEnabledChannels() {
        return List.copyOf(enabled);
    }

    // Returns a copy of the notification history.
    public List<NotificationRecord> getHistory() {
        return List.copyOf(history);
    }

    // Sends a notification through all enabled channels
    // and saves it in the notification history.
    public NotificationRecord send(String message) {

        // Prevents empty or null messages from being sent.
        if (message == null || message.isBlank()) {
            throw new IllegalArgumentException(
                    "Message cannot be blank"
            );
        }

        // Starts with the basic notifier.
        Notifier notifier = basic;

        // Adds each enabled channel to the existing notifier.
        for (String name : enabled) {
            notifier = registry.get(name).apply(notifier);
        }

        // Sends the message and retrieves the channels used.
        List<String> channels = notifier.send(message);

        // Creates a record of the notification.
        NotificationRecord record = new NotificationRecord(
                Instant.now(),
                message,
                channels
        );

        // Adds the notification to the history.
        history.add(record);

        return record;
    }
}