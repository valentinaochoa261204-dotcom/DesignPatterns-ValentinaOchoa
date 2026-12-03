package notifications;

import java.util.Objects;
import java.util.function.Consumer;

// Adds Slack functionality to an existing notifier.
public class SlackDecorator extends NotificationDecorator {

    private final Consumer<String> output;

    // Initializes the Slack decorator with console output.
    public SlackDecorator(Notifier wrapped) {
        this(wrapped, System.out::println);
    }

    // Initializes the Slack decorator with a custom output.
    public SlackDecorator(Notifier wrapped, Consumer<String> output) {
        super(wrapped);

        this.output = Objects.requireNonNull(output);
    }

    // Returns the name of the notification channel.
    @Override
    protected String channelName() {
        return "Slack";
    }

    // Simulates sending a notification through Slack.
    @Override
    protected void deliver(String message) {
        output.accept("[Slack - simulated] " + message);
    }
}