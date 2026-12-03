package notifications;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

// Allows additional notification channels to be added
// to an existing notifier.
public abstract class NotificationDecorator implements Notifier {

    // Stores the notifier that is being wrapped.
    protected final Notifier wrapped;

    // Initializes the decorator with an existing notifier.
    protected NotificationDecorator(Notifier wrapped) {
        this.wrapped = Objects.requireNonNull(wrapped);
    }

    // Returns the name of the notification channel.
    protected abstract String channelName();

    // Defines how the notification is delivered.
    protected abstract void deliver(String message);

    // Sends the notification through the existing notifier
    // and adds the current notification channel.
    @Override
    public List<String> send(String message) {

        // Gets the channels used by the existing notifier.
        List<String> channels = new ArrayList<>(wrapped.send(message));

        // Sends the message through the additional channel.
        deliver(message);

        // Adds the current channel to the list.
        channels.add(channelName());

        return List.copyOf(channels);
    }
}