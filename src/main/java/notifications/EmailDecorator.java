package notifications;

import java.util.Objects;
import java.util.function.Consumer;

// Adds email functionality to an existing notifier.
public class EmailDecorator extends NotificationDecorator {

    private final Consumer<String> output;

    // Initializes the email decorator with console output.
    public EmailDecorator(Notifier wrapped) {
        this(wrapped, System.out::println);
    }

    // Initializes the email decorator with a custom output.
    public EmailDecorator(Notifier wrapped, Consumer<String> output) {
        super(wrapped);

        this.output = Objects.requireNonNull(output);
    }

    // Returns the name of the notification channel.
    @Override
    protected String channelName() {
        return "Email";
    }

    // Simulates sending a notification through email.
    @Override
    protected void deliver(String message) {
        output.accept("[Email - simulated] " + message);
    }
}