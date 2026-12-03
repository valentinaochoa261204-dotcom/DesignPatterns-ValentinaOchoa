package notifications;

import java.util.Objects;
import java.util.function.Consumer;

// Adds SMS functionality to an existing notifier.
public class SMSDecorator extends NotificationDecorator {

    private final Consumer<String> output;

    // Initializes the SMS decorator with console output.
    public SMSDecorator(Notifier wrapped) {
        this(wrapped, System.out::println);
    }

    // Initializes the SMS decorator with a custom output.
    public SMSDecorator(Notifier wrapped, Consumer<String> output) {
        super(wrapped);

        this.output = Objects.requireNonNull(output);
    }

    // Returns the name of the notification channel.
    @Override
    protected String channelName() {
        return "SMS";
    }

    // Simulates sending a notification through SMS.
    @Override
    protected void deliver(String message) {
        output.accept("[SMS - simulated] " + message);
    }
}